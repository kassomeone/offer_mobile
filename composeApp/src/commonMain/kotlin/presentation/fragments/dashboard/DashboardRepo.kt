package presentation.fragments.dashboard

import io.ktor.client.request.get
import models.DashBoardResponse
import network.Ktor
import network.clientDashboardEndPoint
import network.handleApiCall
import utils.Utils.fromJson

class DashboardRepo {

    suspend fun getDashboard(
        onSuccess: (DashBoardResponse) -> Unit,
        onError: () -> Unit = {},
    ) {
        handleApiCall(
            request = { Ktor.client.get(clientDashboardEndPoint) },
            onSuccess = { response ->
                onSuccess(response.fromJson<DashBoardResponse>())
            },
            onError = { onError() },
            onException = { onError() }
        )
    }
}