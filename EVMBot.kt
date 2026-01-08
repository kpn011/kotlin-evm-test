import org.web3j.crypto.*
import org.web3j.protocol.Web3j
import org.web3j.protocol.core.methods.response.EthSendTransaction
import org.web3j.protocol.http.HttpService
import org.web3j.utils.Convert
import org.web3j.utils.Numeric
import java.math.BigDecimal
import java.math.BigInteger
import java.security.SecureRandom
import kotlin.random.Random

class EVMBot {
    fun sendTransaction() {
        val rpcUrl = System.getenv("SEPOLIA_RPC_URL")
        val privateKey = System.getenv("PRIVATE_KEY")
        val senderAddress = System.getenv("SENDER_ADDRESS")
        
        val web3j = Web3j.build(HttpService(rpcUrl))
        
        val recipients = listOf(
            "0xAb5801a7D398351b8bE11C439e05C5B3259aeC9B",
            "0x1Db3439a222C519ab44bb1144fC28167b4Fa6EE6",
            "0x3fC91A3afd70395Cd496C647d5a6CC9D4B2b7FAD"
        )
        
        val randomIndex = Random.nextInt(recipients.size)
        val recipient = recipients[randomIndex]
        
        val minAmount = Convert.toWei(BigDecimal("0.0001"), Convert.Unit.ETHER).toBigInteger()
        val maxAmount = Convert.toWei(BigDecimal("0.001"), Convert.Unit.ETHER).toBigInteger()
        val randomAmount = minAmount + BigInteger.valueOf(Random.nextLong((maxAmount - minAmount).toLong()))
        
        val balance = web3j.ethGetBalance(senderAddress, org.web3j.protocol.core.DefaultBlockParameterName.LATEST).send().balance
        
        if (balance < randomAmount) {
            throw RuntimeException("Insufficient balance")
        }
        
        val nonce = web3j.ethGetTransactionCount(senderAddress, org.web3j.protocol.core.DefaultBlockParameterName.LATEST).send().transactionCount
        
        val gasPrice = web3j.ethGasPrice().send().gasPrice
        
        val credentials = Credentials.create(privateKey)
        
        val rawTransaction = RawTransaction.createEtherTransaction(
            nonce,
            gasPrice,
            BigInteger.valueOf(21000),
            recipient,
            randomAmount
        )
        
        val signedMessage = TransactionEncoder.signMessage(rawTransaction, 11155111L, credentials)
        val hexValue = Numeric.toHexString(signedMessage)
        
        val ethSendTransaction: EthSendTransaction = web3j.ethSendRawTransaction(hexValue).send()
        
        println("Transaction sent: ${ethSendTransaction.transactionHash}")
    }
}

fun main() {
    val bot = EVMBot()
    bot.sendTransaction()
}
