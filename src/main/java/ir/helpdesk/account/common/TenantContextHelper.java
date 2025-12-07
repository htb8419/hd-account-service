package ir.helpdesk.account.common;

public class TenantContextHelper {
    public static final TenantContext testCotext = new TenantContext(1, "test");

    public static TenantContext getCurrentContext() {
        return testCotext ;
    }

    public record TenantContext(Integer id, String name) {
    }
}
