package tn.esprit.inalteradocs.service.impl;

import tn.esprit.inalteradocs.service.SanitizationService;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Service;

@Service
public class SanitizationServiceImpl implements SanitizationService {

    @Override
    public String sanitizeHtml(String html) {
        Safelist safelist = Safelist.relaxed()
                .addTags("h1", "h2", "h3", "br")
                .addAttributes("a", "href", "title");
        return Jsoup.clean(html == null ? "" : html, safelist);
    }
}