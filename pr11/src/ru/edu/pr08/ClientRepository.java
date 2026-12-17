package ru.edu.pr08;

import java.util.HashMap;
import java.util.Map;

// Хранит клиентов
public class ClientRepository {
    // Ключ — ИНН. put заменяет карточку, если такой ИНН уже есть.
    private final Map<String, Client> clientsByInn = new HashMap<>();

    // Сохраняет клиента
    public void save(Client client) {
        clientsByInn.put(client.inn(), client);
    }

    // Ищет клиента
    public Client findByInn(String inn) {
        return clientsByInn.get(inn);
    }
}
