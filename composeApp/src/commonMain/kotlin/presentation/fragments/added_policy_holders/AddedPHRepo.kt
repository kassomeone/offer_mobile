package presentation.fragments.added_policy_holders

import io.ktor.client.request.get
import network.Ktor
import network.getPolicyholderListByUser
import network.handleApiCall
import presentation.fragments.added_policy_holders.models.PolicyHolderResponseItem
import utils.Utils.getMutableList

class AddedPHRepo {

    suspend fun getPolicyHolder(
        onSuccess: (list : MutableList<PolicyHolderResponseItem>) -> Unit,
        onError: () -> Unit = {}
    ){

        handleApiCall(
            request = { Ktor.client.get(getPolicyholderListByUser) },
            onSuccess = { onSuccess(it.getMutableList()) },
            onError = { onError() },
            onException = { onError() }
        )

    }
}