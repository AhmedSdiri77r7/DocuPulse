package tn.esprit.inalteradocs.service;

import tn.esprit.inalteradocs.dto.PublicArticleDetailDto;
import tn.esprit.inalteradocs.dto.PublicArticleListItemDto;

import java.util.List;

public interface PublicArticleService {
    List<PublicArticleListItemDto> list(String languageGroup);
    PublicArticleDetailDto detail(String slug);
}