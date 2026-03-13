package tirocinio;

import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.*;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.abi.datatypes.generated.Uint8;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameter;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.Transaction;
import org.web3j.protocol.core.methods.response.EthCall;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class BlockChainDataFetcher {
    private final String comptrollerAddress;

    // Convenience constant for live mode
    public static final DefaultBlockParameter LATEST = DefaultBlockParameterName.LATEST;

    public BlockChainDataFetcher(){
        comptrollerAddress = "0xfBb21d0380beE3312b33c4353c8936a0F13EF26C";
    }

    // build a DefaultBlockParameter from a block number (for backtesting)
    public static DefaultBlockParameter atBlock(long blockNumber) {
        return DefaultBlockParameter.valueOf(BigInteger.valueOf(blockNumber));
    }

    public List<String> getUserAssetsIn(Web3j web3j, String userAddress, DefaultBlockParameter blockParam) throws Exception {
        Function function = new Function(
                "getAssetsIn",
                List.of(new Address(userAddress)),
                List.of(new TypeReference<DynamicArray<Address>>() {})
        );

        String encoded = FunctionEncoder.encode(function);
        EthCall response = web3j.ethCall(
                Transaction.createEthCallTransaction(null, comptrollerAddress, encoded),
                blockParam
        ).send();

        if (response.hasError() || response.getValue() == null || response.getValue().isEmpty()) {
            return Collections.emptyList();
        }

        List<Type> results = FunctionReturnDecoder.decode(response.getValue(), function.getOutputParameters());
        DynamicArray<Address> assets = (DynamicArray<Address>) results.get(0);
        return assets.getValue().stream().map(Address::getValue).collect(Collectors.toList());
    }

    public BigInteger getCollateralFactorMantissa(Web3j web3j, String mTokenAddress, DefaultBlockParameter blockParam) throws Exception {
        Function function = new Function(
                "markets",
                List.of(new Address(mTokenAddress)),
                Arrays.asList(
                        new TypeReference<Address>() {},
                        new TypeReference<Uint256>() {}
                )
        );

        String encoded = FunctionEncoder.encode(function);
        EthCall response = web3j.ethCall(
                Transaction.createEthCallTransaction(null, comptrollerAddress, encoded),
                blockParam
        ).send();

        if (response.hasError() || response.getValue().isEmpty()) {
            return BigInteger.ZERO;
        }

        List<Type> results = FunctionReturnDecoder.decode(response.getValue(), function.getOutputParameters());
        return ((Uint256) results.get(1)).getValue();
    }

    public BigInteger getBalanceOf(Web3j web3j, String mTokenAddress, String userAddress, DefaultBlockParameter blockParam) throws Exception {
        Function function = new Function(
                "balanceOf",
                List.of(new Address(userAddress)),
                List.of(new TypeReference<Uint256>() {})
        );

        String encoded = FunctionEncoder.encode(function);
        EthCall response = web3j.ethCall(
                Transaction.createEthCallTransaction(null, mTokenAddress, encoded),
                blockParam
        ).send();

        if (response.hasError() || response.getValue().isEmpty()) {
            return BigInteger.ZERO;
        }

        List<Type> results = FunctionReturnDecoder.decode(response.getValue(), function.getOutputParameters());
        return ((Uint256) results.get(0)).getValue();
    }

    public BigInteger getBorrowBalanceStored(Web3j web3j, String mTokenAddress, String userAddress, DefaultBlockParameter blockParam) throws Exception {
        Function function = new Function(
                "borrowBalanceStored",
                List.of(new Address(userAddress)),
                List.of(new TypeReference<Uint256>() {})
        );

        String encoded = FunctionEncoder.encode(function);
        EthCall response = web3j.ethCall(
                Transaction.createEthCallTransaction(null, mTokenAddress, encoded),
                blockParam
        ).send();

        if (response.hasError() || response.getValue().isEmpty()) {
            return BigInteger.ZERO;
        }

        List<Type> results = FunctionReturnDecoder.decode(response.getValue(), function.getOutputParameters());
        return ((Uint256) results.get(0)).getValue();
    }

    public BigInteger getExchangeRateStored(Web3j web3j, String mTokenAddress, DefaultBlockParameter blockParam) throws Exception {
        Function function = new Function(
                "exchangeRateStored",
                Collections.emptyList(),
                Arrays.asList(new TypeReference<Uint256>() {})
        );

        String encoded = FunctionEncoder.encode(function);
        EthCall response = web3j.ethCall(
                Transaction.createEthCallTransaction(null, mTokenAddress, encoded),
                blockParam
        ).send();

        if (response.hasError() || response.getValue().isEmpty()) {
            return BigInteger.ZERO;
        }

        List<Type> results = FunctionReturnDecoder.decode(response.getValue(), function.getOutputParameters());
        return ((Uint256) results.get(0)).getValue();
    }

    public String getUnderlying(Web3j web3j, String mTokenAddress, DefaultBlockParameter blockParam) throws Exception {
        Function function = new Function(
                "underlying",
                Collections.emptyList(),
                List.of(new TypeReference<Address>() {})
        );

        String encoded = FunctionEncoder.encode(function);
        EthCall response = web3j.ethCall(
                Transaction.createEthCallTransaction(null, mTokenAddress, encoded),
                blockParam
        ).send();

        if (response.hasError() || response.getValue().isEmpty()) {
            return "0x0000000000000000000000000000000000000000";
        }

        List<Type> results = FunctionReturnDecoder.decode(response.getValue(), function.getOutputParameters());
        return ((Address) results.get(0)).getValue();
    }

    public BigInteger getUnderlyingDecimals(Web3j web3j, String underlyingAddress, DefaultBlockParameter blockParam) throws Exception {
        Function function = new Function(
                "decimals",
                Collections.emptyList(),
                List.of(new TypeReference<Uint8>() {})
        );

        String encoded = FunctionEncoder.encode(function);
        EthCall response = web3j.ethCall(
                Transaction.createEthCallTransaction(null, underlyingAddress, encoded),
                blockParam
        ).send();

        if (response.hasError() || response.getValue().isEmpty()) {
            return BigInteger.valueOf(18);
        }

        List<Type> results = FunctionReturnDecoder.decode(response.getValue(), function.getOutputParameters());
        return ((Uint8) results.get(0)).getValue();
    }

    public String getUnderlyingSymbol(Web3j web3j, String underlyingAddress, DefaultBlockParameter blockParam) throws Exception {
        Function function = new Function(
                "symbol",
                Collections.emptyList(),
                List.of(new TypeReference<Utf8String>() {})
        );

        String encoded = FunctionEncoder.encode(function);
        EthCall response = web3j.ethCall(
                Transaction.createEthCallTransaction(null, underlyingAddress, encoded),
                blockParam
        ).send();

        if (response.hasError() || response.getValue().isEmpty()) {
            return "UNKNOWN";
        }

        List<Type> results = FunctionReturnDecoder.decode(response.getValue(), function.getOutputParameters());
        return ((Utf8String) results.get(0)).getValue();
    }

    public String formatAmount(BigInteger amount, BigInteger decimals) {
        BigDecimal bigDecimal = new BigDecimal(amount);
        BigDecimal divisor = BigDecimal.TEN.pow(decimals.intValue());
        BigDecimal formatted = bigDecimal.divide(divisor, 6, BigDecimal.ROUND_DOWN);
        return formatted.stripTrailingZeros().toPlainString();
    }
}