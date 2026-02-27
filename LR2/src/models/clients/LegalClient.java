package models.clients;

import core.BlackBox;

import java.util.List;

public class LegalClient extends Client {
    private final List<IndividualClient> owners;

    public LegalClient(String name, List<IndividualClient> owners) {
        super(name);
        this.owners = owners;
    }

    public List<IndividualClient> getOwners() {
        return owners;
    }

    public void addOwner(IndividualClient client) {
        owners.add(client);
        BlackBox.log(new BlackBox.Record<>("Add owner to LegalClient", "client: " + client));
    }

    public void addOwner(LegalClient client) {
        owners.addAll(client.getOwners());
        BlackBox.log(new BlackBox.Record<>("Add all owners to LegalClient", "client: " + client));
    }

    @Override
    public String toString() {
        return "LegalClient{" +
                "owners=" + owners +
                ", key='" + name + '\'' +
                ", models.accounts=" + accounts +
                '}';
    }
}
