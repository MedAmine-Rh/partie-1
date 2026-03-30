package faune.Marine.services;

import java.util.List;

import faune.Marine.entities.FauneMarine;
import faune.Marine.entities.Observation;

public interface IService<T> {
    void ajouter(T t);
    List<T> getAll();
    T getOne(int id);
    void modifier(T t);
    void supprimer(int id);
	FauneMarine getOne(FauneMarine f);
	List<FauneMarine> getAll(FauneMarine t);
	List<Observation> getAll(Observation t);
	Observation getOne(Observation t);
}