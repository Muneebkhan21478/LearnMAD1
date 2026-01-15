package com.example.learnmad1;

public class SliderItem {
    private String title;
    private String description;
    private String buttonText;
    private int buttonColor;
    private int backgroundColor;
    private int iconRes;  // Add this field

    // Constructor with icon
    public SliderItem(String title, String description, String buttonText,
                      int buttonColor, int backgroundColor, int iconRes) {
        this.title = title;
        this.description = description;
        this.buttonText = buttonText;
        this.buttonColor = buttonColor;
        this.backgroundColor = backgroundColor;
        this.iconRes = iconRes;
    }

    // Original constructor (for backward compatibility)
    public SliderItem(String title, String description, String buttonText,
                      int buttonColor, int backgroundColor) {
        this.title = title;
        this.description = description;
        this.buttonText = buttonText;
        this.buttonColor = buttonColor;
        this.backgroundColor = backgroundColor;
        this.iconRes = 0;  // Default to 0 or use a default icon
    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getButtonText() {
        return buttonText;
    }

    public void setButtonText(String buttonText) {
        this.buttonText = buttonText;
    }

    public int getButtonColor() {
        return buttonColor;
    }

    public void setButtonColor(int buttonColor) {
        this.buttonColor = buttonColor;
    }

    public int getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(int backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    public int getIconRes() {
        return iconRes;
    }

    public void setIconRes(int iconRes) {
        this.iconRes = iconRes;
    }
}