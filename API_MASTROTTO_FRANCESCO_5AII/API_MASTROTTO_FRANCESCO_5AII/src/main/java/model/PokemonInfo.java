package model;

public record PokemonInfo(int id, String name, String type1, String type2) {
    @Override
    public String toString() {
        String secondType = (type2 != null && !type2.isBlank()) ? type2 : "nessuno";
        return "ID: #" + id +
                " | Nome: " + name +
                " | Tipo 1: " + type1 +
                " | Tipo 2: " + secondType;
    }
}