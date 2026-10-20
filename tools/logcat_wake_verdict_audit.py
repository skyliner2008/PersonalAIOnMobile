"""ตรวจคำตัดสินของ AI ในระบบปลุก (NOTIFY BUY/SELL, SKIP, AI ล้ม) จาก logcat เทียบกับกราฟจริงจาก TradingView

ไม่ต้องต่อมือถือ: อ่าน logcat ที่ export ไว้ → หา "⏰ WAKE" + คำตัดสินที่ตามมา → ดึงแท่งเทียนจาก TradingView (tvdatafeed, ไม่ต้องล็อกอิน)
→ คำนวณ ณ เวลาที่ปลุกด้วยแท่งที่ปิดแล้ว:
  - ทิศโครงสร้าง H4/H1/M15/M5 ตามนิยามของแอป (swing L=5 → BOS/CHoCH — สูตรเดียวกับ wake_factor_replay.structure) + EMA20/50
  - ตำแหน่งราคาในกรอบ H1 24 แท่ง (0 = ล่างสุด, 100 = บนสุด)
  - หลังปลุก: ราคาลง/ขึ้นสูงสุดกี่ ATR(M15) ใน 60 และ 120 นาที, และชน ±1 ATR ทางไหนก่อน (ภายใน 3 ชม.)
แล้วตั้งธง:
  - NOTIFY: ทิศถูก/ผิด ตามการชน ±1 ATR ครั้งแรก
  - SKIP: มีการเคลื่อน ≥1 ATR ตามมาหรือไม่ (พลาดโอกาสหรือหลบถูก — ต้องดูทิศของสัญญาณประกอบ)
  - เหตุผลของ AI ที่ขัดกับทิศที่คำนวณได้ เช่น "ทุกไทม์เฟรมเป็นขาลง" ทั้งที่มี TF ขาขึ้น

ใช้:  python -X utf8 tools/logcat_wake_verdict_audit.py logcat.txt [--exchange OANDA] [--bars-dir DIR]
      --bars-dir = ใช้ CSV ที่ดึงไว้แล้ว (xau_1m.csv …) หรือเก็บ CSV ที่ดึงใหม่ไว้ที่นั่น
เวลาใน logcat = เวลาของมือถือ, เวลาของ tvdatafeed = เวลาของ PC — สคริปต์ถือว่าทั้งสองเป็นโซนเดียวกัน (ไทย +07)
"""
import argparse
import csv
import os
import re
import sys
import time
from datetime import datetime, timedelta

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import device_wake_audit as A      # noqa: E402  (ema, atr14)
import wake_factor_replay as R     # noqa: E402  (structure = นิยาม trend ของแอป)

TF_MIN = {"1m": 1, "5m": 5, "15m": 15, "1h": 60, "4h": 240}
FETCH_N = {"1m": 5000, "5m": 3000, "15m": 1500, "1h": 1000, "4h": 600}

WAKE_RE = re.compile(r"^(\d{4}-\d\d-\d\d \d\d:\d\d:\d\d)\.\d+ .*⏰ WAKE '(.+?)' (\S+?)@(\S+) events=(\d+) triggers=(\S+) mode=")
SKIP_RE = re.compile(r"⏰ AI SKIP (\S+?)@\S+ \((\w+) ([\d-]+)%?\) — (.*)$")
PUSH_RE = re.compile(r'pushToChat kind=\{"type":"(wake_ai|wake_direct)".*?"side":"(\w+)')
FAIL_RE = re.compile(r"⏰ AI วิเคราะห์ไม่ได้")
BLOCK_RE = re.compile(r"⏰ บล็อก NOTIFY (\w+)")


def parse_logcat(path):
    wakes, cur = [], None
    with open(path, encoding="utf-8", errors="replace") as f:
        for line in f:
            m = WAKE_RE.search(line)
            if m:
                cur = {"t": datetime.strptime(m.group(1), "%Y-%m-%d %H:%M:%S"), "job": m.group(2), "symbol": m.group(3),
                       "tf": m.group(4), "n": int(m.group(5)), "triggers": m.group(6), "verdict": "?", "bias": "", "conf": "",
                       "reason": ""}
                wakes.append(cur)
                continue
            if cur is None or cur["verdict"] != "?":
                continue
            if (m := SKIP_RE.search(line)):
                cur.update(verdict="SKIP", bias=m.group(2), conf=m.group(3), reason=m.group(4).replace("\\n", " ").strip())
            elif (m := PUSH_RE.search(line)):
                cur.update(verdict="NOTIFY" if m.group(1) == "wake_ai" else "AI-FAIL", bias=m.group(2))
            elif FAIL_RE.search(line):
                cur.update(verdict="AI-FAIL")
            elif (m := BLOCK_RE.search(line)):
                cur.update(verdict="BLOCKED", bias=m.group(1))
    return wakes


def tv_symbol(symbol, exchange):
    s = symbol.upper()
    if exchange:
        return exchange, s
    if s.endswith("USDT"):
        return "BINANCE", s
    return "OANDA", s


def load_bars(symbol, exchange, bars_dir):
    ex, sym = tv_symbol(symbol, exchange)
    out = {}
    tv = None
    for tf in TF_MIN:
        path = os.path.join(bars_dir, f"{sym.lower()}_{tf}.csv") if bars_dir else None
        if path and os.path.exists(path):
            rows = list(csv.DictReader(open(path, encoding="utf-8")))
        else:
            if tv is None:
                from tvDatafeed import TvDatafeed, Interval  # pip install tvdatafeed
                tv, iv = TvDatafeed(), {"1m": Interval.in_1_minute, "5m": Interval.in_5_minute, "15m": Interval.in_15_minute,
                                        "1h": Interval.in_1_hour, "4h": Interval.in_4_hour}
            df = None
            for _ in range(3):
                df = tv.get_hist(sym, ex, interval=iv[tf], n_bars=FETCH_N[tf])
                if df is not None and not df.empty:
                    break
                time.sleep(2)
            if df is None or df.empty:
                raise SystemExit(f"TradingView ไม่ส่งข้อมูล {ex}:{sym} {tf}")
            df = df.reset_index()
            if path:
                os.makedirs(bars_dir, exist_ok=True)
                df.to_csv(path, index=False)
            rows = df.astype(str).to_dict("records")
        out[tf] = [(datetime.strptime(r["datetime"][:19], "%Y-%m-%d %H:%M:%S"), float(r["open"]), float(r["high"]),
                    float(r["low"]), float(r["close"]), float(r["volume"])) for r in rows]
    return out


class Market:
    def __init__(self, bars):
        self.b = bars

    def closed(self, tf, t):
        d = timedelta(minutes=TF_MIN[tf])
        return [x for x in self.b[tf] if x[0] + d <= t]

    @staticmethod
    def ms(bs):
        return [(int(x[0].timestamp() * 1000),) + x[1:] for x in bs]

    def trend(self, tf, t):
        bs = self.ms(self.closed(tf, t))[-400:]
        if len(bs) < 60:
            return 0, "n/a"
        tr, ev, _, _ = R.structure(bs)
        last = next((ev[i] for i in range(len(ev) - 1, max(-1, len(ev) - 30), -1) if ev[i]), "-")
        cl = [x[4] for x in bs]
        e20, e50 = A.ema(cl, 20)[-1], A.ema(cl, 50)[-1]
        stack = "↑" if cl[-1] > e20 > e50 else "↓" if cl[-1] < e20 < e50 else "~"
        return tr[-1], f"{ {1: 'UP', -1: 'DOWN', 0: '-'}[tr[-1]]}({last}) ema{stack}"

    def price(self, t):
        c = self.closed("1m", t)
        return c[-1][4] if c else None

    def atr15(self, t):
        return A.atr14(self.ms(self.closed("15m", t)))

    def h1_pos(self, t, p, n=24):
        hs = self.closed("1h", t)[-n:]
        hi, lo = max(x[2] for x in hs), min(x[3] for x in hs)
        return (p - lo) / (hi - lo) * 100 if hi > lo else 50

    def forward(self, t, minutes):
        start = t.replace(second=0)
        return [x for x in self.b["1m"] if start <= x[0] < t + timedelta(minutes=minutes)]

    def excursion(self, t, p, atr, minutes):
        fw = self.forward(t, minutes)
        if not fw:
            return None
        return (p - min(x[3] for x in fw)) / atr, (max(x[2] for x in fw) - p) / atr

    def first_touch(self, t, p, atr, minutes=180):
        for x in self.forward(t, minutes):
            up, dn = x[2] >= p + atr, x[3] <= p - atr
            if up and dn:
                return "BOTH", x[0]
            if up:
                return "UP", x[0]
            if dn:
                return "DOWN", x[0]
        return "none", None


def claim_flags(reason, trends):
    """เหตุผลของ AI ที่ขัดกับทิศที่คำนวณได้"""
    flags = []
    dirs = {tf: d for tf, (d, _) in trends.items()}
    if re.search(r"ทุก(ไทม์เฟรม|\s*TF)", reason) and len({d for d in dirs.values() if d}) > 1:
        flags.append("อ้างว่า 'ทุกไทม์เฟรม' ทิศเดียวกัน แต่ทิศแต่ละ TF ต่างกัน")
    for side, trend_word, d in (("SELL", "ขาลง", -1), ("BUY", "ขาขึ้น", 1)):
        if re.search(rf"สัญญาณ\s*{side}.*ขัดแย้ง.*{trend_word}", reason):
            flags.append(f"บอกว่า {side} ขัดกับ{trend_word} — แต่ {side} ใน{trend_word}คือตามเทรนด์")
    # "H1 และ M15 ยังเป็นขาลง" → H1, M15 ขาลง · "H4 เป็นขาขึ้นขัดแย้งกับ H1 M15 ที่เป็นขาลง" → H4 ขาขึ้น (ไม่ใช่ขาลง)
    more_tfs = r"(?:\s*(?:และ|,|/)?\s*(?:D1|H4|H1|M15|M5|M1))*"
    for tf_th, tf in (("H4", "4h"), ("H1", "1h"), ("M15", "15m")):
        for word, d in (("ขาขึ้น", 1), ("ขาลง", -1)):
            claimed = re.search(rf"{tf_th}{more_tfs}\s*(?:ที่)?\s*(?:ยังคง|ยัง)?\s*เป็น\s*{word}", reason)
            if claimed and dirs.get(tf) not in (d, None, 0):
                flags.append(f"อ้าง {tf_th} {word} แต่คำนวณได้ {'UP' if dirs[tf] == 1 else 'DOWN'}")
    return flags


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("logcat")
    ap.add_argument("--exchange", default=None, help="บังคับ exchange ของ TradingView (เช่น OANDA, BINANCE)")
    ap.add_argument("--bars-dir", default=None)
    a = ap.parse_args()

    wakes = parse_logcat(a.logcat)
    if not wakes:
        raise SystemExit("ไม่พบบรรทัด '⏰ WAKE' ใน logcat")
    by_symbol = {}
    for w in wakes:
        by_symbol.setdefault(w["symbol"], []).append(w)

    for symbol, ws in by_symbol.items():
        mk = Market(load_bars(symbol, a.exchange, a.bars_dir))
        last = mk.b["1m"][-1][0]
        print(f"\n══ {symbol} · {len(ws)} การปลุก · แท่ง 1m ล่าสุด {last} (ช่วงหลังปลุกถูกตัดที่เวลานี้) ══")
        print(f"{'เวลา':5} {'คำตัดสิน':15} {'ราคา':>9} {'ATR15':>6} {'H1pos':>5} | {'H4':17} {'H1':17} {'M15':17} {'M5':17} | "
              f"{'60m ลง/ขึ้น':>11} {'120m ลง/ขึ้น':>12} | ชน±1ATR ก่อน")
        stats = {"NOTIFY_ok": 0, "NOTIFY_bad": 0, "NOTIFY_open": 0, "SKIP_UP": 0, "SKIP_DOWN": 0, "SKIP_flat": 0, "flags": 0}
        for w in ws:
            t = w["t"]
            p, atr = mk.price(t), mk.atr15(t)
            if p is None or not atr:
                print(f"{t:%H:%M} — ไม่มีแท่งของเวลานี้"); continue
            trends = {tf: mk.trend(tf, t) for tf in ["4h", "1h", "15m", "5m"]}
            def ex(m):
                e = mk.excursion(t, p, atr, m)
                return "-" if e is None else f"{e[0]:.1f}/{e[1]:.1f}"
            ft, ft_t = mk.first_touch(t, p, atr)
            verdict = w["verdict"] + (f" {w['bias']}" if w["bias"] else "") + (f" {w['conf']}%" if w["conf"] not in ("", "-") else "")
            note = ""
            if w["verdict"] == "NOTIFY":
                want = "DOWN" if w["bias"] == "SELL" else "UP"
                if ft == want: stats["NOTIFY_ok"] += 1; note = "✓ ทิศถูก"
                elif ft in ("UP", "DOWN", "BOTH"): stats["NOTIFY_bad"] += 1; note = "✗ ทิศผิด"
                else: stats["NOTIFY_open"] += 1; note = "… ยังไม่ถึง ±1 ATR"
            elif w["verdict"] == "SKIP":
                stats[f"SKIP_{ft}" if ft in ("UP", "DOWN") else "SKIP_flat"] += 1
            print(f"{t:%H:%M} {verdict:15} {p:9.2f} {atr:6.2f} {mk.h1_pos(t, p):5.0f} | "
                  f"{trends['4h'][1]:17} {trends['1h'][1]:17} {trends['15m'][1]:17} {trends['5m'][1]:17} | "
                  f"{ex(60):>11} {ex(120):>12} | {ft}{(' ' + ft_t.strftime('%H:%M')) if ft_t else ''} {note}")
            print(f"      ปัจจัย: {w['triggers']}")
            if w["reason"]:
                print(f"      เหตุผล AI: {w['reason']}")
            for fl in claim_flags(w["reason"], trends):
                stats["flags"] += 1
                print(f"      ⚠️ {fl}")
        print(f"\nสรุป {symbol}: NOTIFY ทิศถูก {stats['NOTIFY_ok']} · ผิด {stats['NOTIFY_bad']} · ยังไม่ถึง ±1 ATR {stats['NOTIFY_open']} | "
              f"SKIP แล้วราคาขึ้น ≥1 ATR ก่อน {stats['SKIP_UP']} · ลงก่อน {stats['SKIP_DOWN']} · ไม่ถึง {stats['SKIP_flat']} | "
              f"เหตุผลที่ขัดกับข้อมูล {stats['flags']}")


if __name__ == "__main__":
    main()
