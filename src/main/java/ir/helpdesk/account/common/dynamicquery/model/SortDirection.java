package ir.helpdesk.account.common.dynamicquery.model;

public enum SortDirection {
    ASC,
    DESC;

    public boolean equals(SortDirection dir) {
        return this.name().equals(dir.name());
    }

    public boolean equals(String dir) {
        return this.name().equalsIgnoreCase(dir);
    }

    @Override
    public String toString() {
        return name().toLowerCase();
    }
}
