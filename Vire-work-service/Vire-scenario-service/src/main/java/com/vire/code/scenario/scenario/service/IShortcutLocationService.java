package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.scenario.entity.dto.ShortcutLocationDTO;

import java.util.List;

public interface IShortcutLocationService {

    Long save(ShortcutLocationDTO dto);

    void update(ShortcutLocationDTO dto);

    void delete(Long id);

    List<ShortcutLocationDTO> list();
}
