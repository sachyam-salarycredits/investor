package com.monexo.dto;

import java.util.ArrayList;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class Data{
    public ArrayList<Lsr> lsr = new ArrayList<>();
}