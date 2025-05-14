package com.vire.code.behavior.entity.resp;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


/**
 * 键值对返回
 * @param <E>
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class KVPair<E> {


    private String label;

    private E value;

}
