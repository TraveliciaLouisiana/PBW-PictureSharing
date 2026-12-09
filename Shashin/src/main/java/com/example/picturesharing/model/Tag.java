package com.example.picturesharing.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

//representasi tag 
@Getter 
@Setter 
@NoArgsConstructor 
public class Tag {
    private Integer idTag;
    private String namaTag;
    private long count;
}

