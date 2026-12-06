package com.model;

import com.location.Address;
import com.location.MapTools;

import java.util.ArrayList;
import java.util.UUID;
import java.util.Iterator;
import java.util.EnumSet;

/**
 * Represents a list of relief requests in the hurricane relief system.
 * @author Olivia Casper
 */
public class RequestList implements Iterable<Request> {
    private static RequestList instance;
    private ArrayList<Request> requests;

    /**
     * Creates the request list and loads the requests from the data loader.
     */
    private RequestList() {
        requests = DataLoader.getRequests();
    }

    /**
     * Returns the singleton instance of RequestList
     * @return the singleton RequestList instance
     */
    public static RequestList getInstance() {
        if (instance == null) {
            instance = new RequestList();
        }
        return instance;
    }
    /**
     * Returns an Arraylist of requests
     * @return the ArrayList<Request> of requests
     */
    public ArrayList<Request> getRequests(){
        return requests;
    }

    /**
     * Adds a new request to the system
     * @param requestType the type(s) of relief request
     * @param requester the user who submitted the request
     * @param forSomeoneElse whether the request is for someone else
     * @param location the location of the request
     * @param description a description of the request
     * @return the newly added request
     */
    public Request addRequest(EnumSet<RequestType> requestType, User requester, 
                              boolean forSomeoneElse, Address location, String description) {
        Request request = new Request(requestType, requester, forSomeoneElse, location, description);
        requests.add(request);
        return request;
    }

    /**
     * Adds an existing request to the system
     * @param request the request to add
     * @return true if the request was added successfully, false otherwise
     */
    public boolean addRequest(Request request) {
        return requests.add(request);
    }

    /**
     * Removes a request from the system
     * @param request the request to remove
     * @return true if the request was removed successfully, false otherwise
     */
    public boolean removeRequest(Request request) {
        return requests.remove(request);
    }

    /**
     * Updates an existing request in the system
     * @param request the request to update
     * @return true if the request was updated successfully, false otherwise
     */
    public boolean updateRequest(Request request) {
        // Find the existing request with the same ID and replace it
        for (int i = 0; i < requests.size(); i++) {
            if (requests.get(i).getId().equals(request.getId())) {
                requests.set(i, request);
                return true;
            }
        }
        return false;
    }

    /**
     * Gets the ArrayList of Requests based on the search criteria
     * @param requestId searches by the request id
     * @param location searches by the location
     * @param type search by the type of the request
     * @param user search by the submission of the request or the requests the volunteer can respond to
     * @param status search by the status of the request
     * @param volunter searches the request based on if the volunteer is qualified to assist
     * @return an ArrayList of filtered requests
     */
    public ArrayList<Request> searchRequest(UUID requestId, Address location, RequestType type, User user, RequestStatus status, User volunteer, boolean ascending){ //Refer to Tristan for volunteerOrUser explanation it is to avoid same type parameter
        ArrayList<Request> results = new ArrayList<Request>(requests);
        if(volunteer != null){ //Removes the requests that arent submitted status
            results = findVolunteerRequests(volunteer, results);
        }
        if(location != null){ //Removes the requests based on the locations requirements
            results = findRequestsByDistance(location, results);
        }
        if(type != null){ //Removes the requests based on the type
            results = findRequestsByType(type, results);
        }
        if(status != null){ //Removes the requests based on status
            results = findRequestsByStatus(status, results);
        }
        if(user != null){ //Removes the requests based on user submission
            results = findRequestsByUser(user, results);
        }
        if(ascending){
            return results;
        }
        else if(!ascending){
            ArrayList<Request> reversedResults = new ArrayList<Request>();
            for(int i = results.size() - 1; i >= 0; i--){
                reversedResults.add(results.get(i));
            }
            return reversedResults;
        }
        return null;
    }

    /**
     * Gets a request by its unique identifier
     * @param requestId the unique identifier of the request
     * @return the request with the matching ID
     */
    public Request getRequestById(UUID requestId, ArrayList<Request> requests) {
        for (Request request : requests) {
            if (request.getId().equals(requestId)) {
                return request;
            }
        }
        return null;
    }

    /**
     * Finds requests ordered by distance from a location
     * @param location the location to search from
     * @return the requests ordered from closest to farthest
     */
    public ArrayList<Request> findRequestsByDistance(Address location, ArrayList<Request> requests) {
        return MapTools.getInstance().sortByDrivingDistance(location, requests, Request::getLocation);
    }

    /**
     * Finds requests containing a specific request type
     * @param type the request type to search for
     * @return the requests containing the specified request type
     */
    public ArrayList<Request> findRequestsByType(RequestType type, ArrayList<Request> requests) {
        ArrayList<Request> results = new ArrayList<Request>();
        
        for (Request request : requests) {
            if (request.getRequestType().contains(type)) {
                results.add(request);
            }
        }
        return results;
    }

    /**
     * Finds requests submitted by a user
     * @param user the user who submitted the requests
     * @return the requests submitted by the user
     */
    public ArrayList<Request> findRequestsByUser(User user, ArrayList<Request> requests) {
        ArrayList<Request> results = new ArrayList<Request>();
        
        for (Request request : requests) {
            if (request.getRequester().equals(user)) {
                results.add(request);
            }
        }
        return results;
    }

    /**
     * Finds requests by their status
     * @param status the request status to search for
     * @return the requests with the specified status
     */
    public ArrayList<Request> findRequestsByStatus(RequestStatus status, ArrayList<Request> requests) {
        ArrayList<Request> results = new ArrayList<Request>();
        
        for (Request request : requests) {
            if (request.getStatus() == status) {
                results.add(request);
            }
        }
        return results;
    }

    /**
     * Finds available requests for a volunteer, ordered from closest to farthest.
     * @param volunteer the volunteer user
     * @param requests the requests to search
     * @return the available requests sorted by driving distance
     */
    public ArrayList<Request> findVolunteerRequests(User volunteer, ArrayList<Request> requests) {
        ArrayList<Request> results = new ArrayList<Request>();

        for (Request request : requests) {
            if (request.getStatus() == RequestStatus.SUBMITTED) {
                results.add(request);
            }
        }
        return findRequestsByDistance(volunteer.getLocation(), results);
    }

    /**
     * Saves the requests in the system
     * @return true if the requests were saved successfully, false otherwise
     */
    public boolean saveRequests() {
        return DataWriter.saveRequests(requests);
    }

    /**
     * Returns an iterator over the requests in the system
     * @return an iterator over the requests
     */
    @Override
    public Iterator<Request> iterator() {
        return requests.iterator();
    }
}
