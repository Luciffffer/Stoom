package be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic;

public class Cosmetic {
    private CosmeticId cosmeticId;
    private String name;
    private String Description;
    private String imageUrl;
    private String previewImageUrl;
    private int tokenPrice;
    private CosmeticType cosmeticType;


    public Cosmetic(CosmeticId cosmeticId, CosmeticType cosmeticType, String description, String imageUrl, String name, String previewImageUrl, int tokenPrice) {
        this.cosmeticId = cosmeticId;
        this.cosmeticType = cosmeticType;
        Description = description;
        this.imageUrl = imageUrl;
        this.name = name;
        this.previewImageUrl = previewImageUrl;

        if (tokenPrice < 0) {
            throw new IllegalArgumentException("Token price cannot be negative");
        }
        this.tokenPrice = tokenPrice;
    }


    public CosmeticId getCosmeticId() {return cosmeticId;}
    public String getName() {return name;}
    public String getDescription() {return Description;}
    public String getImageUrl() {return imageUrl;}
    public String getPreviewImageUrl() {return previewImageUrl;}
    public int getTokenPrice() {return tokenPrice;}
    public CosmeticType getCosmeticType() {return cosmeticType;}
}
