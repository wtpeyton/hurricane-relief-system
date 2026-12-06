package com.model;

import com.location.Address;

import java.util.ArrayList;
import java.util.EnumSet;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.FileReader;
import java.time.Instant;
import java.util.UUID;

/**
 * Loads data from JSON files for the hurricane relief system.
 * @author Jack Andrin
 */
public class DataLoader extends DataConstants {
    /**
     * Private constructor to prevent instantiation.
     */
    private DataLoader() {

    }

    /**
     * Retrieves the list of users.
     * @return ArrayList of User objects.
     */
    public static ArrayList<User> getUsers() {
        ArrayList<User> users = new ArrayList<User>();
        try (FileReader fileReader = new FileReader(USERS_FILE_PATH);) {
            JSONArray usersArray = (JSONArray) new JSONParser().parse(fileReader);
            for (Object obj : usersArray) {
                JSONObject userJson = (JSONObject) obj;

                UUID userId = UUID.fromString((String) userJson.get(USER_ID));
                Address location = getAddress((JSONObject) userJson.get(USER_LOCATION));
                String firstName = (String) userJson.get(USER_FIRST_NAME);
                String lastName = (String) userJson.get(USER_LAST_NAME);
                String password = (String) userJson.get(USER_PASSWORD);
                String phoneNumber = (String) userJson.get(USER_PHONE_NUMBER);

                EnumSet<Permission> permissions = getPermissions((JSONArray) userJson.get(USER_PERMISSIONS));
                EnumSet<Credential> credentials = getCredentials((JSONArray) userJson.get(USER_CREDENTIALS));
                ArrayList<ReliefResource> equipment = getSupplies((JSONArray) userJson.get(USER_EQUIPMENT));

                User user = new User(userId, location, firstName, lastName, password, phoneNumber, permissions, credentials, equipment);
                for (Person dependent : getDependents((JSONArray) userJson.get(USER_DEPENDENTS))) {
                    user.addDependent(dependent);
                }
                for (Pet pet : getUserPets((JSONArray) userJson.get(USER_PETS))) {
                    user.addPet(pet);
                }
                users.add(user);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return users;
    }

    /**
     * Retrieves the list of requests.
     * @return ArrayList of Request objects.
     */
    public static ArrayList<Request> getRequests() {
        ArrayList<Request> requests = new ArrayList<Request>();
        try (FileReader fileReader = new FileReader(REQUESTS_FILE_PATH);) {
            JSONArray requestsArray = (JSONArray) new JSONParser().parse(fileReader);
            for (Object obj : requestsArray) {
                JSONObject requestJson = (JSONObject) obj;

                UUID requestId = UUID.fromString((String) requestJson.get(REQUEST_ID));
                User requester = UserList.getInstance().getUser(UUID.fromString((String) requestJson.get(REQUEST_REQUESTER)));
                if (requester == null) {
                    System.err.println("Skipping request " + requestId
                            + " because its requester no longer exists.");
                    continue;
                }
                ArrayList<User> responders = getResponders((JSONArray) requestJson.get(REQUEST_RESPONDERS));
                Instant createdAt = Instant.parse((String) requestJson.get(REQUEST_CREATED_AT));
                int priority = ((Long) requestJson.get(REQUEST_PRIORITY)).intValue();
                EnumSet<RequestType> requestType = getRequestTypes((JSONArray) requestJson.get(REQUEST_TYPE));
                Address location = getAddress((JSONObject) requestJson.get(REQUEST_LOCATION));
                String description = (String) requestJson.get(REQUEST_DESCRIPTION);
                RequestStatus status = RequestStatus.valueOf((String) requestJson.get(REQUEST_STATUS));
                String comment = (String) requestJson.get(REQUEST_COMMENT);
                boolean forSomeoneElse = (Boolean) requestJson.get(REQUEST_FOR_SOMEONE_ELSE);

                Request request = new Request(requestId, requester, responders, createdAt, priority, requestType, location, description, status, comment, forSomeoneElse);
                requests.add(request);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return requests;
    }

    /**
     * Retrieves the list of shelters.
     * @return ArrayList of Shelter objects.
     */
    public static ArrayList<Shelter> getShelters() {
    return getShelters(SHELTERS_FILE_PATH);
    }

    /**
     * Collects the shelters from shelters.json
     * @param filePath The string of the file path to shelters.json
     * @return the ArrayList of Shelters that is collected from shelters.json
     */
    public static ArrayList<Shelter> getShelters(String filePath) {
            ArrayList<Shelter> shelters = new ArrayList<Shelter>();
            try (FileReader fileReader = new FileReader(filePath);) {
                JSONArray sheltersArray = (JSONArray) new JSONParser().parse(fileReader);
                for (Object obj : sheltersArray) {
                    JSONObject shelterJson = (JSONObject) obj;

                    UUID shelterId = UUID.fromString((String) shelterJson.get(SHELTER_ID));
                    String name = (String) shelterJson.get(SHELTER_NAME);
                    Address location = getAddress((JSONObject) shelterJson.get(SHELTER_LOCATION));
                    int capacity = ((Long) shelterJson.get(SHELTER_CAPACITY)).intValue();
                    boolean petAcceptance = (Boolean) shelterJson.get(SHELTER_PET_ACCEPTANCE);

                    ArrayList<ReliefResource> supplies = getSupplies((JSONArray) shelterJson.get(SHELTER_SUPPLIES));
                    
                    MedicalService medicalService = MedicalService.valueOf((String) shelterJson.get(SHELTER_MEDICAL_SERVICE));
                    boolean vetService = (Boolean) shelterJson.get(SHELTER_VET_SERVICE);
                    Accessibility accessibility = Accessibility.valueOf((String) shelterJson.get(SHELTER_ACCESSIBILITY));
                    User shelterAdmin = UserList.getInstance().getUser(UUID.fromString((String) shelterJson.get(SHELTER_ADMIN)));

                    ArrayList<Person> occupants = getOccupants((JSONArray) shelterJson.get(SHELTER_OCCUPANTS));
                    ArrayList<String> pets = getPets((JSONArray) shelterJson.get(SHELTER_PETS));

                    Shelter shelter = new Shelter(shelterId, name, location, capacity, petAcceptance, 
                    supplies, medicalService, vetService, accessibility, shelterAdmin, occupants, pets);
                    shelters.add(shelter);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return shelters;
        }

    /**
     * Retrieves the hurricane data.
     * @return Hurricane object.
     */
    public static Hurricane getHurricane() {
        Hurricane hurricane = null;
        try (FileReader fileReader = new FileReader(HURRICANE_FILE_PATH);) {
            JSONObject hurricaneJson = (JSONObject) new JSONParser().parse(fileReader);
            UUID hurricaneId = UUID.fromString((String) hurricaneJson.get(HURRICANE_ID));
            String name = (String) hurricaneJson.get(HURRICANE_NAME);
            ArrayList<String> affectedZipCodes = getAffectedZipCodes((JSONArray) hurricaneJson.get(HURRICANE_AFFECTED_ZIP_CODES));
            HurricaneStatus currentStatus = HurricaneStatus.valueOf((String) hurricaneJson.get(HURRICANE_STATUS));
            boolean active = (Boolean) hurricaneJson.get(HURRICANE_ACTIVE);

            hurricane = new Hurricane(hurricaneId, name, affectedZipCodes, currentStatus, active);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return hurricane;
    }

    /**
     * Formats the permissions into a EnumSet
     * @param permissionArray The JSONArray of the permissions
     * @return the enum set of permissions 
     */
    private static EnumSet<Permission> getPermissions(JSONArray permissionsArray) {
        EnumSet<Permission> permissions = EnumSet.noneOf(Permission.class);
        for (Object permission : permissionsArray) {
            permissions.add(Permission.valueOf((String) permission));
        }
        return permissions;
    }

    /**
     * Formats the credentials into a EnumSet
     * @param credentialsArray The JSONArray of the credentials
     * @return the enum set of credentials 
     */
    private static EnumSet<Credential> getCredentials(JSONArray credentialsArray) {
        EnumSet<Credential> credentials = EnumSet.noneOf(Credential.class);
        for (Object credential : credentialsArray) {
            credentials.add(Credential.valueOf((String) credential));
        }
        return credentials;
    }
    
    /**
     * Converts a JSON address object into an Address.
     * @param addressJson the JSON object holding street, city, state and zip
     * @return the Address, or null if none was stored
     */
    private static Address getAddress(JSONObject addressJson) {
        if (addressJson == null) {
            return null;
        }
        return new Address(
            (String) addressJson.get(ADDRESS_STREET),
            (String) addressJson.get(ADDRESS_CITY),
            (String) addressJson.get(ADDRESS_STATE),
            (String) addressJson.get(ADDRESS_ZIP));
    }

    /**
     * Writes the supplies into an ArrayList<ReliefResource>
     * @param suppliesArray the JSONArray from the json file 
     * @return the ArrayList of Relief resources
     */
    private static ArrayList<ReliefResource> getSupplies(JSONArray suppliesArray) {
        ArrayList<ReliefResource> supplies = new ArrayList<ReliefResource>();
        if (suppliesArray == null) return supplies;
        for (Object supplyObj : suppliesArray) {
            JSONObject supplyJson = (JSONObject) supplyObj;
            UUID resourceId = UUID.fromString((String) supplyJson.get(RESOURCE_ID));
            String type = (String) supplyJson.get(RESOURCE_TYPE);
            int quantity = ((Long) supplyJson.get(RESOURCE_QUANTITY)).intValue();
            Address supplyLocation = getAddress((JSONObject) supplyJson.get(RESOURCE_LOCATION));
            supplies.add(new ReliefResource(resourceId, type, quantity, supplyLocation));
        }
        return supplies;
    }

    private static ArrayList<Person> getDependents(JSONArray dependentsArray) {
        ArrayList<Person> dependents = new ArrayList<Person>();
        if (dependentsArray == null) return dependents;
        for (Object dependentObj : dependentsArray) {
            JSONObject dependentJson = (JSONObject) dependentObj;
            String name = (String) dependentJson.get(PERSON_NAME);
            int age = ((Long) dependentJson.get(PERSON_AGE)).intValue();
            dependents.add(new Person(name, age));
        }
        return dependents;
    }

    private static ArrayList<Pet> getUserPets(JSONArray petsArray) {
        ArrayList<Pet> pets = new ArrayList<Pet>();
        if (petsArray == null) return pets;
        for (Object petObj : petsArray) {
            JSONObject petJson = (JSONObject) petObj;
            String name = (String) petJson.get(PET_NAME);
            PetType petType = PetType.valueOf((String) petJson.get(PET_TYPE));
            pets.add(new Pet(name, petType));
        }
        return pets;
    }

    /**
     * Collects the responders from the json file  
     * @param respondersArray the JSONArray from the json file
     * @return the ArrayList of Users 
     */
    private static ArrayList<User> getResponders(JSONArray respondersArray) {
        ArrayList<User> responders = new ArrayList<User>();
        for (Object responderObj : respondersArray) {
            UUID responderId = UUID.fromString((String) responderObj);
            User responder = UserList.getInstance().getUser(responderId);
            if (responder != null) {
                responders.add(responder);
            } else {
                System.err.println("Ignoring request responder that no longer exists: "
                        + responderId);
            }
        }
        return responders;
    }
    /**
     * Collects the Request Types from the json file
     * @param requestTypesArray the JSONArray from the json file 
     * @return an EnumSet of the Request Types 
     */
    private static EnumSet<RequestType> getRequestTypes(JSONArray requestTypesArray) {
        EnumSet<RequestType> requestTypes = EnumSet.noneOf(RequestType.class);
        for (Object requestType : requestTypesArray) {
            requestTypes.add(RequestType.valueOf((String) requestType));
        }
        return requestTypes;
    }

    /**
     * Collects the affected zip codes from the json file 
     * @param zipCodesArray the jsonArray from the json file 
     * @return an arraylist of the affected zip codes
     */
    private static ArrayList<String> getAffectedZipCodes(JSONArray zipCodesArray) {
        ArrayList<String> zipCodes = new ArrayList<String>();
        for (Object zipCode : zipCodesArray) {
            zipCodes.add((String) zipCode);
        }
        return zipCodes;
    }
    /**
     * Collects the Occupants from the json file 
     * @param occupantsArray the json array from the json file
     * @return an arraylist of the occupants 
     */
    private static ArrayList<Person> getOccupants(JSONArray occupantsArray) {
        ArrayList<Person> occupants = new ArrayList<Person>();
        for (Object occupantObj : occupantsArray) {
            JSONObject occupantJson = (JSONObject) occupantObj;
            String name = (String) occupantJson.get("name");
            int age = ((Long) occupantJson.get("age")).intValue();
            occupants.add(new Person(name, age));
        }
        return occupants;
    }
    /**
     * Collects the pets from the json file
     * @param petsArray the json array from the json file 
     * @return an arraylist of the pets
     */
    private static ArrayList<String> getPets(JSONArray petsArray) {
        ArrayList<String> pets = new ArrayList<String>();
        for (Object petObj : petsArray) {
            pets.add((String) petObj);
        }
        return pets;
    }

    /**
     * Main method to test the DataLoader class.
     * @param args Command-line arguments.
     */
    public static void main(String[] args) {
        // Load, print, save shelters.json
        UserList.getInstance();
        ArrayList<Shelter> shelters = getShelters();
        for (Shelter shelter : shelters) {
            System.out.println(shelter);
        }
        DataWriter.saveShelters(shelters);
    }
}
