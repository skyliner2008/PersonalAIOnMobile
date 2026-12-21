package com.skyliner2008.jarvis.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skyliner2008.jarvis.automation.backtest.TradingAccount
import com.skyliner2008.jarvis.i18n.LocalStrings
import com.skyliner2008.jarvis.ui.theme.JarvisTheme

@Composable
fun RiskStatusCard(
    account: TradingAccount,
    riskPct: Double? = null,
    maxDailyLossPct: Double = 5.0,
    maxDrawdownPct: Double = 10.0,
    killSwitchActive: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val tr = LocalStrings.current.trading
    val dailyLoss = (-account.todayPnL / account.balance * 100.0).coerceAtLeast(0.0)
    val drawdown = ((account.balance - account.equity) / account.balance * 100.0).coerceAtLeast(0.0)
    val allowed = !killSwitchActive && dailyLoss < maxDailyLossPct && drawdown < maxDrawdownPct
    Card(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = JarvisTheme.Card)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(tr.riskEngineHeader, fontSize = 12.sp)
                Text(if (allowed) "✅ ${tr.passLabel}" else "🚫 ${tr.blockedLabel}", fontSize = 12.sp)
            }
            Text("${tr.balance} ${'$'}%.2f   ${tr.equity} ${'$'}%.2f".format(account.balance, account.equity), fontSize = 13.sp)
            Text("${tr.freeMargin} ${'$'}%.2f   ${tr.positionsLabel} %d".format(account.freeMargin, account.openPositions), fontSize = 12.sp)
            Text("Risk %s   Daily Loss %.2f%%   DD %.2f%%".format(riskPct?.let { "%.2f%%".format(it) } ?: "—", dailyLoss, drawdown), fontSize = 12.sp)
            Text(if (killSwitchActive) tr.killSwitchActive else "${tr.exposurePrefix}%.2f%%".format(account.currentExposurePct), fontSize = 11.sp)
        }
    }
}
