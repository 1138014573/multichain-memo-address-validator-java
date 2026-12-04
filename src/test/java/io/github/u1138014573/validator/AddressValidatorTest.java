package io.github.u1138014573.validator;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AddressValidatorTest {
    @Test
    void validAddresses() {
        assertTrue(AddressValidator.isValidAddress("eth", "0xdAC17F958D2ee523a2206206994597C13D831ec7"));
        assertTrue(AddressValidator.isValidAddress("btc", "bc1qar0srrr7xfkvy5l643lydnw9re59gtzzwf5mdq"));
        assertTrue(AddressValidator.isValidAddress("sol", "7vfCXTUXx5WJV5JADk17DUJ4ksgau7utNKj4b963voxs"));

        var xrp = AddressValidator.inspectAddress("xrp", "rEb8TK3gBgk5auZkwc6sHnwrGVJH8DuaLh", "");
        assertTrue(xrp.valid());
        assertTrue(xrp.memoSensitive());
    }

    @Test
    void invalidAddresses() {
        assertFalse(AddressValidator.isValidAddress("eth", "0x0000000000000000000000000000000000000000"));
        assertFalse(AddressValidator.isValidAddress("btc", "invalid"));
        assertFalse(AddressValidator.isValidAddress("unknown", "abc"));
    }
}
