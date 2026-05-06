package CommonUtil;

public class AccuracyResult {

    private int total;
    private int matchedRows;
    private int notFoundCount;
    private double phoneAccuracy;
    private double nameAccuracy;
    private double emailAccuracy;
    private boolean hasEmailColumn;

    public AccuracyResult(int total, int matchedRows, int notFoundCount,
                          double phoneAccuracy, double nameAccuracy,
                          double emailAccuracy, boolean hasEmailColumn) {
        this.total         = total;
        this.matchedRows   = matchedRows;
        this.notFoundCount = notFoundCount;
        this.phoneAccuracy = phoneAccuracy;
        this.nameAccuracy  = nameAccuracy;
        this.emailAccuracy = emailAccuracy;
        this.hasEmailColumn = hasEmailColumn;
    }

    public int     getTotal()          { return total; }
    public int     getMatchedRows()    { return matchedRows; }
    public int     getNotFoundCount()  { return notFoundCount; }
    public double  getPhoneAccuracy()  { return phoneAccuracy; }
    public double  getNameAccuracy()   { return nameAccuracy; }
    public double  getEmailAccuracy()  { return emailAccuracy; }
    public boolean hasEmailColumn()    { return hasEmailColumn; }
}