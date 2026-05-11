package com.grio.picturebackend.api.imagesearch;

import com.grio.picturebackend.api.imagesearch.model.ImageSearchResult;
import com.grio.picturebackend.api.imagesearch.sub.GetImageFirstUrlApi;
import com.grio.picturebackend.api.imagesearch.sub.GetImageListApi;
import com.grio.picturebackend.api.imagesearch.sub.GetImagePageUrlApi;

import java.util.List;

/**
 * 图片搜索接口
 */
public class ImageSearchApiFacade {
    /**
     * 图片搜索
     */
    public static List<ImageSearchResult> searchImages(String imageUrl) {
        String imagePageUrl = GetImagePageUrlApi.getImagePageUrl(imageUrl);
        String imageFirstUrl = GetImageFirstUrlApi.getImageFirstUrl(imagePageUrl);
        List<ImageSearchResult> imageList = GetImageListApi.getImageList(imageFirstUrl);
        return imageList;
    }

    public static void main(String[] args) {
        List<ImageSearchResult> imageSearchResults = searchImages("https://grio-picture-1326966241.cos.ap-nanjing.myqcloud.com/space/1984075130253541378/2025-10-31_6d71MKYbjH2NkX6r.webp");
        System.out.println("imageSearchResults = " + imageSearchResults);
    }
}
