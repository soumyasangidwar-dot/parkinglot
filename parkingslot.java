public class parkingslot {

    private int slotId;
    private boolean occupied;

    public parkingslot(int slotId) {
        this.slotId = slotId;
        this.occupied = false;
    }

    public int getSlotId() {
        return slotId;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }
}