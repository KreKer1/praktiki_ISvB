package ru.edu.pr08;

import java.util.HashMap;
import java.util.Map;

public class ClientRepository {
    // Ключ — ИНН. put заменяет карточку, если такой ИНН уже есть.
    private final Map<String, Client> clientsByInn = new HashMap<>();

    public void save(Client client) {
        clientsByInn.put(client.inn(), client);
    }

    public Client findByInn(String inn) {
        return clientsByInn.get(inn);
    }
}
