package com.example.AccomodationReservationManagementMvc.exception;
/*
unchecked exception

When loading account and/or reservations from file if the file does not exist throw unchecked user defined exception called IllegalLoadException when violation detected.
The exception will extend RuntimeException. The exception message should indicate what failed (account file versus reservation file) and the filename that could not be loaded.
The message should include the account’s number that was being loaded.

 */
//The IllegalLoadException class inherits the properties from the parent RuntimeException class.
public class IllegalLoadException extends RuntimeException {

    private String fileName;  //file name of the account


    public IllegalLoadException(String fileName) {
/*
call super passing message: "..."
assign parameter fileName to attribute fileName
 */
        super("Illegal Load cannot be null or empty or only have white space.");

        this.fileName = fileName;
    }

    public String toString() {
        /*
        generate and return meaningful message:  this.getClass().getSimpleName() + ": ... ";
         */
        return this.getClass().getSimpleName() + ": \"" + this.fileName + "\" cannot be null or empty or only have white space.";
    }
}

