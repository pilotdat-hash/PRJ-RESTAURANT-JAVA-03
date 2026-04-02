package model;

public class DiningTable {
    private int id;
    private String tableName;
    private int capacity;
    private String status; // AVAILABLE, OCCUPIED

    public DiningTable(int id, String tableName, int capacity, String status) {
        this.id = id;
        this.tableName = tableName;
        this.capacity = capacity;
        this.status = status;
    }

    // Getters
    public int getId() { return id; }
    public String getTableName() { return tableName; }
    public String getStatus() { return status; }
    public int getCapacity() { return capacity; }
}