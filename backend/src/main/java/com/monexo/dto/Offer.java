package com.monexo.dto;

import java.util.ArrayList;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Offer{
    public boolean success;
    public int response_code;
    public String entity;
    public String user_name;
    public String ext_uid;
    public int count;
    public ArrayList<Item> items = new ArrayList<Item>();
}
