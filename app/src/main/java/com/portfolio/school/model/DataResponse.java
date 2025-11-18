package com.portfolio.school.model;

public class DataResponse {

    private final int isUser;
    private final String prompt;
    private final String imageUri;

    public DataResponse(int isUser, String prompt, String imageUri) {
        this.isUser = isUser;
        this.prompt = prompt;
        this.imageUri = imageUri;
    }

    public int isUser() { // 또는 public int getIsUser()
        return isUser;
    }

    public String getPrompt() {
        return prompt;
    }

    public String getImageUri() {
        return imageUri;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DataResponse that = (DataResponse) o;
        if (isUser != that.isUser) return false;
        if (!prompt.equals(that.prompt)) return false;
        return imageUri.equals(that.imageUri);
    }

    @Override
    public int hashCode() {
        int result = isUser;
        result = 31 * result + prompt.hashCode();
        result = 31 * result + imageUri.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return "DataResponse{" +
                "isUser=" + isUser +
                ", prompt='" + prompt + '\'' +
                ", imageUri='" + imageUri + '\'' +
                '}';
    }
}
