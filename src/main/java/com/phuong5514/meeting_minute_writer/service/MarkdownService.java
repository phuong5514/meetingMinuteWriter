package com.phuong5514.meeting_minute_writer.service;

import org.springframework.stereotype.Service;

import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;

@Service
public class MarkdownService {
    private static final Parser parser = Parser.builder().build();
    private static final HtmlRenderer renderer = HtmlRenderer.builder().build();
    
    public String markdownToHtml(String markdown) {
        return renderer.render(parser.parse(markdown));
    }

}
