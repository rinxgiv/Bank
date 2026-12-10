package people.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import people.Owner;
import people.factories.OwnerFactory;

import java.util.ArrayList;
import java.util.List;

@Singleton
public class OwnerService {

    @Inject
    private OwnerFactory ownerFactory;

    private final List<Owner> owners = new ArrayList<>();

    public Owner createOwner(String name, String lastname) {
        Owner owner = ownerFactory.createOwner(name, lastname);
        owners.add(owner);

        return owner;
    }

    public List<Owner> getOwners() {
        return owners;
    }
}
