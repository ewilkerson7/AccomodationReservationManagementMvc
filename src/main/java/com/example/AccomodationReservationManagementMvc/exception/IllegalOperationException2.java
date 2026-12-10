package com.example.AccomodationReservationManagementMvc.exception;

/*
unchecked exception

 On cancelling or completing reservation if it cannot be finalized, throw unchecked user defined exception called IllegalOperationException when violation is detected.
 The exception will extend RuntimeException. The generated exception message should indicate the operation that was attempted, account id, reservation number, and details
  why exactly it failed.

 */
//The IllegalOperationException class inherits the properties from the parent RuntimeException class.
public class IllegalOperationException2 extends RuntimeException {

    private String confirmationNumber; // unique confirmation number for the accommodation reservation

    private String reservationStatus;  // reservationStatus for the accommodation reservation


    public IllegalOperationException2(String confirmationNumber, String reservationStatus){
/*
call super passing message: "..."

assign parameter confirmationNumber to attribute confirmationNumber
assign parameter details to attribute details

 */
        super("Illegal Operation is no match found.");
        this.confirmationNumber = confirmationNumber;
        this.reservationStatus = reservationStatus;
    }
    public String toString(){
                       /*
        generate and return meaningful message:  this.getClass().getSimpleName() + ": ...";
         */

        return this.getClass().getSimpleName() + ": " + this.confirmationNumber + " and " + this.reservationStatus + " is no match found.";
    }
}