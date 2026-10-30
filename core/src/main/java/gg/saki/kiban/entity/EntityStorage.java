package gg.saki.kiban.entity;

import java.util.List;

public interface EntityStorage {

    String getName();

    List<Entity> findAll();

    int updateAll(Entity... entities);

    void updateById(Entity entity);

    void deleteById(Entity entity);

}
