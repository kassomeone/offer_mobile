package presentation.fragments.agent_dashboard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import presentation.components.CustomExposedDropdownMenuBox
import utils.language.language_manager.LanguageManager

@Composable
fun AgentDashboard() {

    val viewModel = remember { AgentDashboardViewModel() }
    var selectedProduct by remember {
        mutableStateOf(filterValue.entries.first().toPair())
    }

    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
            //.verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CustomExposedDropdownMenuBox(
            label = LanguageManager.currentStrings.selectCompany,
            selected = selectedProduct,
            options = filterValue,
            onSelected = {product ->
                selectedProduct = product.toPair()
                viewModel.getDashboardChartData(product.value)
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(10.dp),
            style = MaterialTheme.typography.titleMedium,
            text = viewModel.dashboardChartDataResponse?.desc.toString(),
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))
        SmoothAreaChart(data = viewModel.dashboardChartData)
        DataSection(viewModel, state)
    }

}

val filterValue = mapOf(
    LanguageManager.currentStrings.currentMonth to "current-month",
    LanguageManager.currentStrings.lastMonth to "last-month",
    LanguageManager.currentStrings.currentYear to "current-year",
    LanguageManager.currentStrings.lastYear to "last-year"
)

