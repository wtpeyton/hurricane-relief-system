package com.model;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumSet;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.location.Address;
/**
 * @author William Peyton
 * DataWriter to write from lists to json file.
 */
public class DataWriter extends DataConstants {
    /**
     * Private Constructor to prevent instantiation
     */
    private DataWriter(){

    }
    /**
     * Saves the list of users to JSON
     * @param users ArrayList of Users
     * @return boolean whether it works or not
     */
    public static boolean saveUsers(ArrayList<User> users){

        JSONArray userArray = new JSONArray();

        for (User user: users) {
            JSONObject currentUser = new JSONObject();
            //Adding all of the items into the user object
            currentUser.put(USER_ID, user.getUserId().toString());
            currentUser.put(USER_LOCATION, createAddressObject(user.getLocation()));
            currentUser.put(USER_FIRST_NAME, user.getFirstName());
            currentUser.put(USER_LAST_NAME, user.getLastName());
            currentUser.put(USER_PASSWORD, user.getPassword());
            currentUser.put(USER_PHONE_NUMBER, user.getPhoneNumber());
            currentUser.put(USER_PERMISSIONS, createPermissionArray(user));
            currentUser.put(USER_CREDENTIALS, createCredentialArray(user));
            currentUser.put(USER_EQUIPMENT, createEquipmentArray(user));
            currentUser.put(USER_DEPENDENTS, createDependentsArray(user));
            currentUser.put(USER_PETS, createUserPetsArray(user));
            //Adding the user object to the user array.
            userArray.add(currentUser);
        }
        try (FileWriter file = new FileWriter(USERS_FILE_PATH)) {
            //Writing the userArray to the file
            file.write(userArray.toJSONString());
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    /**
     * Converts the ShelterList to a JSON File 
     * @param shelters the ArrayList of Shelters in ShelterList
     * @return boolean if it succeeds or fails
     */
    public static boolean saveShelters(ArrayList<Shelter> shelters) {
    return saveShelters(shelters, SHELTERS_FILE_PATH);
}

/**
 * Saves Shetlters to shelters.json
 * @param shelters the arraylist of shelters
 * @param filePath the string of the file path
 * @return
 */
public static boolean saveShelters(ArrayList<Shelter> shelters,
                                   String filePath) {
    JSONArray shelterArray = new JSONArray();

    for (Shelter shelter : shelters) {
        JSONObject currentShelter = new JSONObject();
        currentShelter.put(SHELTER_ACCESSIBILITY, shelter.getAccessibility().name());
        currentShelter.put(SHELTER_ADMIN, shelter.getShelterAdmin().getUserId().toString());
        currentShelter.put(SHELTER_CAPACITY, shelter.getCapacity());
        currentShelter.put(SHELTER_ID, shelter.getShelterId().toString());

        currentShelter.put(SHELTER_LOCATION, createAddressObject(shelter.getLocation()));

        currentShelter.put(SHELTER_MEDICAL_SERVICE, shelter.getMedicalService().name());
        currentShelter.put(SHELTER_NAME, shelter.getName());
        currentShelter.put(SHELTER_PET_ACCEPTANCE, shelter.isPetAcceptance());
        currentShelter.put(SHELTER_VET_SERVICE, shelter.isVetService());
        currentShelter.put(SHELTER_SUPPLIES, createEquipmentArray(shelter));
        currentShelter.put(SHELTER_OCCUPANTS, createOccupantsArray(shelter));
        currentShelter.put(SHELTER_PETS, createPetsArray(shelter));

        shelterArray.add(currentShelter);
    }

    try (FileWriter file = new FileWriter(filePath)) {
        file.write(shelterArray.toJSONString());
        return true;
    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}
    /**
     * Converts the RequestsList to a JSON File
     * @param requests the ArrayList<Request> from Requests
     * @return boolean if it succeeds or fails
     */
    public static boolean saveRequests(ArrayList<Request> requests){
        JSONArray requestArray = new JSONArray();
        for(Request request : requests){
            JSONObject currentRequest = new JSONObject();
            currentRequest.put(REQUEST_COMMENT, request.getComment());
            currentRequest.put(REQUEST_CREATED_AT, request.getCreatedAt().toString());
            currentRequest.put(REQUEST_DESCRIPTION, request.getDescription());
            currentRequest.put(REQUEST_FOR_SOMEONE_ELSE, request.isForSomeoneElse());
            currentRequest.put(REQUEST_ID, request.getId().toString());

            currentRequest.put(REQUEST_LOCATION, createAddressObject(request.getLocation()));
            
            currentRequest.put(REQUEST_PRIORITY, request.getPriority());
            currentRequest.put(REQUEST_REQUESTER, request.getRequester().getUserId().toString());
            currentRequest.put(REQUEST_RESPONDERS, createRespondersArray(request));
            currentRequest.put(REQUEST_STATUS, request.getStatus().name());
            currentRequest.put(REQUEST_TYPE, createTypeArray(request));
            
            requestArray.add(currentRequest);
        }
        try (FileWriter file = new FileWriter(REQUESTS_FILE_PATH)) {
            file.write(requestArray.toJSONString());
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    /**
     * Converts HurricaneList to a JSON file
     * @param hurricane from Hurricane List
     * @return boolean if it succeeds or fails
     */
    public static boolean saveHurricane(Hurricane hurricane){
        JSONObject hurricaneObject = new JSONObject();
        hurricaneObject.put(HURRICANE_ID, hurricane.getHurricaneId().toString());
        hurricaneObject.put(HURRICANE_NAME, hurricane.getName());
        hurricaneObject.put(HURRICANE_STATUS, hurricane.getStatus().name());
        hurricaneObject.put(HURRICANE_ACTIVE, hurricane.isActive());
        hurricaneObject.put(HURRICANE_AFFECTED_ZIP_CODES, createZipArray(hurricane));
        try (FileWriter file = new FileWriter(HURRICANE_FILE_PATH)) {
            file.write(hurricaneObject.toJSONString());
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    /**
     * Converts all the affected zip codes into a JSONArray
     * @param hurricane that is affecting the zip codes
     * @return JSONArray of zip codes
     */
    private static JSONArray createZipArray(Hurricane hurricane){
        JSONArray zipArray = new JSONArray();
        for(String zip : hurricane.getAffectedZipCodes()){
            zipArray.add(zip);
        }
        return zipArray;
    }
    /**
     * Converts all the types of a request to a JSONArray
     * @param request the request class that holds the types
     * @return JSONArray of the request types
     */
    private static JSONArray createTypeArray(Request request){
        JSONArray requestTypes = new JSONArray();
        for(RequestType type : request.getRequestType()){
            requestTypes.add(type.name());
        }
        return requestTypes;
    }
    /**
     * Converts all the responders of a request to a JSONArray
     * @param request the request class that holds the responders
     * @return JSONArray of the request responders
     */
    private static JSONArray createRespondersArray(Request request){
        JSONArray requestResponders = new JSONArray();
        for(User responder : request.getResponders()){
            requestResponders.add(responder.getUserId().toString());
        }
        return requestResponders;
    }
    /**
     * Iterates through the credentials of the User and converts them to a JSONArray
     * @param user The user whose credentials are being iterated
     * @return A JSONArray of the credentials
     */
    private static JSONArray createCredentialArray(User user){
        JSONArray credentials = new JSONArray();
        EnumSet<Credential> iterable = user.getCredentials();

        for(Credential item : iterable){
            credentials.add(item.name());
        }

        return credentials;
    }
    /**
     * Iterates through the permissions of the User and converts them to a JSONArray
     * @param user The user whose permissions are being iterated
     * @return A JSONArray of the permissions
     */
    private static JSONArray createPermissionArray(User user){
        JSONArray permissions = new JSONArray();
        EnumSet<Permission> iterable = user.getPermissions();

        for(Permission item : iterable){
            permissions.add(item.name());
        }

        return permissions;
    }
    /**
     * Converts an Address into a JSONObject
     * @param address the address to convert
     * @return a JSONObject of the address, or null if there is no address
     */
    private static JSONObject createAddressObject(Address address){
        if(address == null){
            return null;
        }
        JSONObject addressObject = new JSONObject();
        addressObject.put(ADDRESS_STREET, address.getStreet());
        addressObject.put(ADDRESS_CITY, address.getCity());
        addressObject.put(ADDRESS_STATE, address.getState());
        addressObject.put(ADDRESS_ZIP, address.getZip());
        return addressObject;
    }
    /**
     * Iterates through a Users equipment and coverts them to a JSONArray
     * @param user the current user that we need to convert
     * @return A JSONArray of the equipment
     */
    private static JSONArray createEquipmentArray(User user){
        JSONArray equipment = new JSONArray();
        ArrayList<ReliefResource> iterable = user.getEquipment();

        for(ReliefResource item : iterable){
            JSONObject currentResource = new JSONObject();
            currentResource.put(RESOURCE_ID, item.getResourceId().toString());
            currentResource.put(RESOURCE_LOCATION, createAddressObject(item.getLocation()));
            currentResource.put(RESOURCE_QUANTITY, item.getQuantity());
            currentResource.put(RESOURCE_TYPE, item.getType());

            equipment.add(currentResource);
        }
        
        return equipment;
    }

    private static JSONArray createDependentsArray(User user) {
        JSONArray dependents = new JSONArray();
        for (Person dependent : user.getDependents()) {
            JSONObject dependentJson = new JSONObject();
            dependentJson.put(PERSON_NAME, dependent.getName());
            dependentJson.put(PERSON_AGE, dependent.getAge());
            dependents.add(dependentJson);
        }
        return dependents;
    }

    private static JSONArray createUserPetsArray(User user) {
        JSONArray pets = new JSONArray();
        for (Pet pet : user.getPets()) {
            JSONObject petJson = new JSONObject();
            petJson.put(PET_NAME, pet.getName());
            petJson.put(PET_TYPE, pet.getPetType().name());
            pets.add(petJson);
        }
        return pets;
    }
    /**
     * Iterates through the Shelter Supplies and converts to a JSONArray
     * @param shelter a shelter item
     * @return a JSONArray of the supplies
     */
    private static JSONArray createEquipmentArray(Shelter shelter){
        JSONArray equipment = new JSONArray();
        ArrayList<ReliefResource> iterable = shelter.getSupplies();

        for(ReliefResource item : iterable){
            JSONObject currentResource = new JSONObject();
            currentResource.put(RESOURCE_ID, item.getResourceId().toString());
            currentResource.put(RESOURCE_LOCATION, createAddressObject(item.getLocation()));
            currentResource.put(RESOURCE_QUANTITY, item.getQuantity());
            currentResource.put(RESOURCE_TYPE, item.getType());

            equipment.add(currentResource);
        }
        
        return equipment;
    }

    /**
     * Creates an array for the Occupants
     * @param shelter the shetler that the occupants stay
     * @return returns a JSONArray of the occupants
     */
    private static JSONArray createOccupantsArray(Shelter shelter){
        JSONArray occupantsArray = new JSONArray();
        ArrayList<Person> occupants = shelter.getOccupants();

        for (Person occupant : occupants) {
            JSONObject occupantJson = new JSONObject();
            occupantJson.put("name", occupant.getName());
            occupantJson.put("age", occupant.getAge());
            occupantsArray.add(occupantJson);
        }

        return occupantsArray;
    }

    
    /**
     * Creates an array for the Pets
     * @param shelter the shetler that the pets stay
     * @return returns a JSONArray of the pets
     */
    private static JSONArray createPetsArray(Shelter shelter){
        JSONArray petsArray = new JSONArray();
        ArrayList<String> pets = shelter.getPets();

        for (String pet : pets) {
            petsArray.add(pet);
        }

        return petsArray;
    }
}
