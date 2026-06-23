package com.monexo.dto;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class Item{
    private int type_id;
    private String title;
    private String screen_code;
    private String icon_url;
    private String gif_url;
    private int id;
    private String fly_vedio_url;
}