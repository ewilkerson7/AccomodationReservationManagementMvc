package com.example.AccomodationReservationManagementMvc.exception;

/*
unchecked exception

 On adding account or adding reservation to an account, if duplicate account/reservation exists throw unchecked user defined exception called DuplicateObjectException
 when violation detected.
 The exception will extend RuntimeException.
 The generated exception message should indicate the number of the account and/or reservation number and why it failed.

 */

//The DuplicateObjectException class inherits the properties from the parent RuntimeException class.
public class DuplicateObjectException extends RuntimeException {

    private String confirmationNumber; // unique confirmation number for the accommodation reservation

    public DuplicateObjectException(String confirmationNumber){
/*
call super passing message: "..."
assign parameter confirmationNumber to attribute confirmationNumber
 */
        super("Duplicate Object is duplicate.");

        this.confirmationNumber = confirmationNumber;

    }

    public String toString(){
                /*
        generate and return meaningful message:  this.getClass().getSimpleName() + ": ...";
         */

        return this.getClass().getSimpleName() + ": "  + this.confirmationNumber + " is duplicate.";
    }
}