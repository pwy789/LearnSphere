package com.pwy.entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Set;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class SystemRole {

    private String id;

    private String role;

    private Set<String> authorities;

}
