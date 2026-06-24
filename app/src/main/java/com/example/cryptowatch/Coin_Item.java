package com.example.cryptowatch;

public class Coin_Item {
    private String ImageResource;
    private String CoinName;
    private String CoinAccronym;
    private String CoinIdentifier;
    private String CoinChange;
    private String CoinUUID;
    private String[] SparkLine;
    private String Price;

    public Coin_Item(String imageResource, String coinName, String coinID, String change, String coinUUID, String[] sparkLine, String price, String coinAccronym){
        ImageResource = imageResource;
        CoinName = coinName;
        CoinIdentifier = coinID;
        CoinChange = change;
        CoinUUID = coinUUID;
        SparkLine = sparkLine;
        Price = price;
        CoinAccronym = coinAccronym;
    }

    public Coin_Item(String image) { }

    public String getImageResource() { return ImageResource; }

    public String getCoinIdentifier() {
        return CoinIdentifier;
    }

    public String getCoinName() {
        return CoinName;
    }

    public String getCoinHistory() {
        return CoinChange;
    }

    public String getCoinUUID() {
        return CoinUUID;
    }

    public String getCoinChange() { return CoinChange; }

    public String[] getSparkLine() { return SparkLine; }

    public String getPrice() { return Price; }

    public void setImageResource(String iconUrl) { ImageResource = iconUrl;}

    public void setCoinName(String coinName) { CoinName = coinName; }

    public void setCoinIdentifier(String coinIdentifier) {
        CoinIdentifier = coinIdentifier;
    }

    public void setCoinChange(String coinChange) {
        CoinChange = coinChange;
    }

    public void setCoinUUID(String coinUUID) {
        CoinUUID = coinUUID;
    }

    public void setSparkLine(String[] sparkLine) {
        SparkLine = sparkLine;
    }

    public void setPrice(String price) {
        Price = price;
    }

    public String getCoinAccronym() { return CoinAccronym; }

    public void setCoinAccronym(String coinAccronym) { CoinAccronym = coinAccronym; }
}
