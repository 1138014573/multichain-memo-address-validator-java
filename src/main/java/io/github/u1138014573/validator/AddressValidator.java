package io.github.u1138014573.validator;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * Deterministic offline validator for multi-chain cryptocurrency addresses
 * and destination memo/tag requirements.
 */
public final class AddressValidator {

    /**
     * Result of validating a destination address and optional memo.
     */
    public record Result(boolean valid, String family, boolean memoSensitive, String error) {}

    private record ChainSpec(String family, Pattern pattern, boolean memoSensitive) {}

    private static final Pattern ZERO_EVM = Pattern.compile("^0x0{40}$");

    private static final Map<String, ChainSpec> SPECS = Map.ofEntries(
        Map.entry("btc", new ChainSpec("btc", Pattern.compile("^(bc1[a-z0-9]{25,87}|[13][a-km-zA-HJ-NP-Z1-9]{25,34})$"), false)),
        Map.entry("bitcoin", new ChainSpec("btc", Pattern.compile("^(bc1[a-z0-9]{25,87}|[13][a-km-zA-HJ-NP-Z1-9]{25,34})$"), false)),
        Map.entry("eth", new ChainSpec("evm", Pattern.compile("^0x[0-9a-fA-F]{40}$"), false)),
        Map.entry("ethereum", new ChainSpec("evm", Pattern.compile("^0x[0-9a-fA-F]{40}$"), false)),
        Map.entry("evm", new ChainSpec("evm", Pattern.compile("^0x[0-9a-fA-F]{40}$"), false)),
        Map.entry("sol", new ChainSpec("sol", Pattern.compile("^[1-9A-HJ-NP-Za-km-z]{32,44}$"), false)),
        Map.entry("solana", new ChainSpec("sol", Pattern.compile("^[1-9A-HJ-NP-Za-km-z]{32,44}$"), false)),
        Map.entry("tron", new ChainSpec("tron", Pattern.compile("^T[1-9A-HJ-NP-Za-km-z]{33}$"), false)),
        Map.entry("trx", new ChainSpec("tron", Pattern.compile("^T[1-9A-HJ-NP-Za-km-z]{33}$"), false)),
        Map.entry("ton", new ChainSpec("ton", Pattern.compile("^(EQ|UQ)[A-Za-z0-9_-]{46}$"), true)),
        Map.entry("xrp", new ChainSpec("xrp", Pattern.compile("^r[1-9A-HJ-NP-Za-km-z]{24,34}$"), true)),
        Map.entry("cosmos", new ChainSpec("cosmos", Pattern.compile("^cosmos1[a-z0-9]{38}$"), true)),
        Map.entry("atom", new ChainSpec("cosmos", Pattern.compile("^cosmos1[a-z0-9]{38}$"), true)),
        Map.entry("xlm", new ChainSpec("stellar", Pattern.compile("^G[A-Z2-7]{55}$"), true)),
        Map.entry("stellar", new ChainSpec("stellar", Pattern.compile("^G[A-Z2-7]{55}$"), true))
    );

    private AddressValidator() {}

    /**
     * Validates an address for the given chain and reports whether a memo/tag may be required.
     *
     * @param chain network identifier (e.g. btc, eth, sol, xrp)
     * @param address destination address string
     * @param memo optional destination memo/tag
     * @return validation result
     */
    public static Result inspectAddress(String chain, String address, String memo) {
        if (chain == null) {
            return new Result(false, "", false, "unsupported network");
        }
        ChainSpec spec = SPECS.get(chain.trim().toLowerCase());
        if (spec == null) {
            return new Result(false, "", false, "unsupported network");
        }
        if (address == null) {
            return new Result(false, spec.family(), spec.memoSensitive(), "empty or whitespace");
        }
        String trimmed = address.trim();
        if (trimmed.isEmpty() || !trimmed.equals(address)) {
            return new Result(false, spec.family(), spec.memoSensitive(), "empty or whitespace");
        }
        if ("evm".equals(spec.family()) && ZERO_EVM.matcher(trimmed).matches()) {
            return new Result(false, spec.family(), spec.memoSensitive(), "evm zero address");
        }
        if (!spec.pattern().matcher(trimmed).matches()) {
            return new Result(false, spec.family(), spec.memoSensitive(), "invalid format");
        }
        return new Result(true, spec.family(), spec.memoSensitive(), null);
    }

    /**
     * Returns true if address matches the deterministic format for chain.
     *
     * @param chain network identifier
     * @param address destination address string
     * @return true if valid
     */
    public static boolean isValidAddress(String chain, String address) {
        return inspectAddress(chain, address, "").valid();
    }
}
