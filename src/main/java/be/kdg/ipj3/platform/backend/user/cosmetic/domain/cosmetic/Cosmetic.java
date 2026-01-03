package be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic;

public class Cosmetic {
    private final CosmeticId cosmeticId;
    private final String name;
    private final String Description;
    private final String imageUrl;
    private final String previewImageUrl;
    private final int tokenPrice;
    private final CosmeticType cosmeticType;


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
