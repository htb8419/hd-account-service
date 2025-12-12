package ir.helpdesk.account.common.dynamicquery.model;

public record FieldAttribute(String alias, String path, boolean sortable) {
    public FieldAttribute(String alias, String path) {
        this(alias, path, true);
    }
}
