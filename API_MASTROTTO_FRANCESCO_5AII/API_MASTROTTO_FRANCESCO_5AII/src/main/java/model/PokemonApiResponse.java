package model;

import java.util.List;

public record PokemonApiResponse(int id, String name, List<TypeSlot> types) {
    public record TypeSlot(int slot, TypeInfo type) {}
    public record TypeInfo(String name) {}

    public PokemonInfo toPokemonInfo() {
        String t1 = (types != null && !types.isEmpty()) ? types.get(0).type().name() : "";
        String t2 = (types != null && types.size() > 1) ? types.get(1).type().name() : null;
        return new PokemonInfo(id, name.toLowerCase(), t1, t2);
    }
}