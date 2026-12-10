
/*
 * VeriAuto Java User Interface
 * ============================
 *
 * CS 166 Project - Phase 2
 * Database Management Systems
 * University of California - Riverside
 *
 * Target DBMS: 'Postgres'
 * 
 * This program is built on top of the lab 6 EmbeddedSQL.java template
 *
 */

import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.PreparedStatement; // for parameterized SQL statements

public class VeriAuto {

   // reference to physical database connection.
   private Connection _connection = null;

   // handling the keyboard inputs through a BufferedReader
   // This variable can be global for convenience.
   static BufferedReader in = new BufferedReader(
                                new InputStreamReader(System.in));
      
   // the user_id of whoever logged in; used by save and view saved
   static int currentUserId = -1;

   /**
    * Creates a new instance of VeriAuto and connects to the database
    *
    * @param dbname the name of the database
    * @param dbport the port number of the PostgreSQL server
    * @param user the user name used to login to the database
    * @param passwd the user login password
    * @throws java.sql.SQLException when failed to make a connection.
    */
   public VeriAuto (String dbname, String dbport, String user, String passwd) throws SQLException {

      System.out.print("Connecting to database...");
      try{
         // constructs the connection URL
         String url = "jdbc:postgresql://localhost:" + dbport + "/" + dbname;
         System.out.println ("Connection URL: " + url + "\n");

         // obtain a physical connection
         this._connection = DriverManager.getConnection(url, user, passwd);
         System.out.println("Done");
      }catch (Exception e){
         System.err.println("Error - Unable to Connect to Database: " + e.getMessage() );
         System.out.println("Make sure you started postgres on this machine");
         System.exit(-1);
      }//end catch
   }//end VeriAuto

   /**
    * Method to execute an update SQL statement.  Update SQL instructions
    * includes CREATE, INSERT, UPDATE, DELETE, and DROP.
    *
    * @param sql the input SQL string
    * @throws java.sql.SQLException when update failed
    */
   public void executeUpdate (String sql) throws SQLException {
      // creates a statement object
      Statement stmt = this._connection.createStatement ();

      // issues the update instruction
      stmt.executeUpdate (sql);

      // close the instruction
      stmt.close ();
   }//end executeUpdate

   /**
    * executeQuery from Lab6 created the statement, ran the query, and printed the results
    * 
    * so we split it into 
    * 
    * executeQuery(query)          - for queries with no user input (Statement)
    * executeQuery(query, input)   - for queries with one value typed in by the user
    *                                (PreparedStatement) 
    * printResult(rs)              - prints the results; shared by both methods
    */

   /**
    * Method to execute an input query SQL instruction (i.e. SELECT).  This
    * method issues the query to the DBMS and outputs the results to
    * standard out.
    *
    * @param query the input query string
    * @return the number of rows returned
    * @throws java.sql.SQLException when failed to execute the query
    */
   public int executeQuery (String query) throws SQLException {
      // creates a statement object
      Statement stmt = this._connection.createStatement ();

      // issues the query instruction
      ResultSet rs = stmt.executeQuery (query);

      int rowCount = printResult(rs);
      stmt.close ();
      return rowCount;
   }//end executeQuery

   /**
    * Method to execute a SELECT query that has one value typed in by the user.
    * The query uses a ? where the value goes, and PreparedStatement fills it in
    * safely, so the user's input can never change the SQL itself.
    *
    * @param query the input query string with one ?
    * @param input the value typed in by the user
    * @return the number of rows returned
    * @throws java.sql.SQLException when failed to execute the query
    */
   public int executeQuery (String query, String input) throws SQLException {
      // creates a prepared statement object and fills in the ?
      PreparedStatement stmt = this._connection.prepareStatement (query);
      stmt.setString (1, input);

      // issues the query instruction
      ResultSet rs = stmt.executeQuery ();

      int rowCount = printResult(rs);
      stmt.close ();
      return rowCount;
   }//end executeQuery

      /**
    * Same as executeQuery(query, input), but for queries with several ?s.
    * inputs[0] fills the first ?, inputs[1] the second, and so on.
    */
   public int executeQuery (String query, String[] inputs) throws SQLException {
      PreparedStatement stmt = this._connection.prepareStatement (query);
      for (int i = 0; i < inputs.length; i++)
         stmt.setString (i + 1, inputs[i]);

      ResultSet rs = stmt.executeQuery ();
      int rowCount = printResult(rs);
      stmt.close ();
      return rowCount;
   }//end executeQuery

   /**
    * Runs an INSERT, UPDATE or DELETE that has ?s filled in by the user.
    * @return how many rows were changed (0 means nothing matched)
    */
   public int executeUpdate (String sql, String[] inputs) throws SQLException {
      PreparedStatement stmt = this._connection.prepareStatement (sql);
      for (int i = 0; i < inputs.length; i++)
         stmt.setString (i + 1, inputs[i]);

      int rows = stmt.executeUpdate ();
      stmt.close ();
      return rows;
   }//end executeUpdate
   /**
    * Method to output the rows of a query result to standard out.
    *
    * @param rs the result set returned by a query
    * @return the number of rows returned
    * @throws java.sql.SQLException when failed to read the result
    */
   private int printResult (ResultSet rs) throws SQLException {
      /*
       ** obtains the metadata object for the returned result set.  The metadata
       ** contains row and column info.
       */
      ResultSetMetaData rsmd = rs.getMetaData ();
      int numCol = rsmd.getColumnCount ();
      int rowCount = 0;

      // iterates through the result set and output them to standard out.
      boolean outputHeader = true;
      while (rs.next()){
         if(outputHeader){
            for(int i = 1; i <= numCol; i++){
               System.out.printf("%-18s ", rsmd.getColumnName(i));
            }
            System.out.println();
            outputHeader = false;
         }
         for (int i=1; i<=numCol; ++i)
            System.out.printf("%-18s ", rs.getString (i));
         System.out.println ();
         ++rowCount;
      }//end while
      return rowCount;
   }//end printResult

   /**
    * Method to close the physical connection if it is open.
    */
   public void cleanup(){
      try{
         if (this._connection != null){
            this._connection.close ();
         }//end if
      }catch (SQLException e){
         // ignored.
      }//end try
   }//end cleanup

   /**
    * The main execution method
    *
    * @param args the command line arguments: <dbname> <port> <user>
    */
   public static void main (String[] args) {
      if (args.length != 3) {
         System.err.println (
            "Usage: " +
            "java [-classpath <classpath>] " +
            VeriAuto.class.getName () +
            " <dbname> <port> <user>");
         return;
      }//end if

      Greeting();
      VeriAuto esql = null;
      try{
         // use postgres JDBC driver.
         Class.forName ("org.postgresql.Driver").newInstance ();
         // instantiate the VeriAuto object and creates a physical
         // connection.
         String dbname = args[0];
         String dbport = args[1];
         String user = args[2];
         esql = new VeriAuto (dbname, dbport, user, "");
         Login(esql);

                  boolean keepon = true;
         while(keepon) {
            System.out.println("\nMAIN MENU");
            System.out.println("---------");
            System.out.println("1. Insert Records");
            System.out.println("2. Search cars (make/model, price, mileage)");
            System.out.println("3. Mark my listing sold");
            System.out.println("4. Delete Records (unsave a listing)");
            System.out.println("5. Find cars by color");
            System.out.println("6. Find Clean Cars (No Accidents)");
            System.out.println("7. Save a listing");
            System.out.println("8. View my saved listings");
            System.out.println("9. View my reports");
            System.out.println("10. Report a listing");
            System.out.println("0. < EXIT");

            switch (readChoice()){
               case 1: InsertRecords(esql); break;
               case 2: SearchCars(esql); break;
               case 3: MarkListingSold(esql); break;
               case 4: DeleteRecords(esql); break;
               case 5: FindCarsByColor(esql); break;
               case 6: CleanSellers(esql); break;
               case 7: SaveListing(esql); break;
               case 8: ViewSavedListings(esql); break;
               case 9: ViewMyFlags(esql); break;
               case 10: FlagListing(esql); break;
               case 0: keepon = false; break;
               default : System.out.println("Unrecognized choice!"); break;
            }//end switch
         }//end while
      }catch(Exception e) {
         System.err.println (e.getMessage ());
      }finally{
         // make sure to close the connection.
         try{
            if(esql != null) {
               System.out.print("Disconnecting from database...");
               esql.cleanup ();
               System.out.println("Done\n\nBye !");
            }//end if
         }catch (Exception e) {
            // ignored.
         }//end try
      }//end try
   }//end main

   public static void Greeting(){
      System.out.println(
         "\n\n*******************************************************\n" +
         "                VeriAuto User Interface                \n" +
         "*******************************************************\n");
   }//end Greeting

   /*
    * Reads the users choice given from the keyboard
    * @int
    **/
   public static int readChoice() {
      int input;
      // returns only if a correct value is given.
      do {
         System.out.print("Please make your choice: ");
         try { // read the integer, parse it and break.
            input = Integer.parseInt(in.readLine());
            break;
         }catch (Exception e) {
            System.out.println("Your input is invalid!");
            continue;
         }//end try
      }while (true);
      return input;
   }//end readChoice

   // Insert new records (placeholder)
   public static void InsertRecords(VeriAuto esql){
      System.out.println("Insert Records is not implemented yet.");
   }//end InsertRecords

   // Search for and retrieve records (placeholder)
   public static void SearchRecords(VeriAuto esql){
      System.out.println("Search and Retrieve Records is not implemented yet.");
   }//end SearchRecords

   // Update existing records (placeholder)
   public static void UpdateRecords(VeriAuto esql){
      System.out.println("Update Records is not implemented yet.");
   }//end UpdateRecords

   // Delete records (placeholder)
   public static void DeleteRecords(VeriAuto esql){
      System.out.println("Delete Records is not implemented yet.");
   }//end DeleteRecords

   // Find all cars of a color typed in by the user (example: White).
   public static void FindCarsByColor(VeriAuto esql){
      try{
         System.out.print("\tEnter color: ");
         String input = in.readLine();

         String query = "SELECT V.vin, V.make, V.model, V.year, V.color " +
                        "FROM vehicle V " +
                        "WHERE LOWER(V.color) = LOWER(?) " +
                        "ORDER BY V.make, V.model, V.year";

         int rowCount = esql.executeQuery(query, input);
         System.out.println ("total row(s): " + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
   }//end FindCarsByColor

   // Displays clean cars for buyers: active listings with a clean title, frame damage, 
   // and no history report that shows an accident.
   public static void CleanSellers(VeriAuto esql){
      try{
         String query = "SELECT L.listing_id, V.year, V.make, V.model, L.asking_price, L.mileage " +
                        "FROM listing L " +
                        "JOIN vehicle V ON V.vin = L.vin " +
                        "WHERE L.status = 'active' " +
                        "AND V.title_status = 'clean' AND V.frame_damage = false " +
                        "AND EXISTS (SELECT * FROM vehicle_history_report R WHERE R.vin = V.vin) " +
                        "AND NOT EXISTS (SELECT * FROM vehicle_history_report R " +
                        "                WHERE R.vin = V.vin AND R.accident_reported = true) " +
                        "ORDER BY L.asking_price";

         int rowCount = esql.executeQuery(query);
         System.out.println ("total row(s): " + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
   }//end CleanSellers

   // Log in by email (email is UNIQUE) and it remembers the user's ID.
   // We could delete this or do the login another way I just added it for now for the SaveListing Query
   public static void Login(VeriAuto esql){
      while (currentUserId == -1){
         try{
            System.out.print("Log in with your email: ");
            String email = in.readLine().trim().toLowerCase();

            PreparedStatement stmt = esql._connection.prepareStatement(
               "SELECT user_id, first_name FROM users WHERE LOWER(email) = ?");
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()){
               currentUserId = rs.getInt(1);
               System.out.println("Welcome, " + rs.getString(2) + "! (user ID " + currentUserId + ")\n");
            }else{
               System.out.println("No account with that email. Try again.");
            }
            stmt.close();
         }catch(Exception e){
            System.out.println("Error: " + e.getMessage());
         }
      }
   }//end Login

   // Save a listing for the logged-in user. The (user_id, listing_id) key stops duplicates.
   public static void SaveListing(VeriAuto esql){
      try{
         System.out.print("\tListing ID to save: ");
         int listingId = Integer.parseInt(in.readLine().trim());
         String[] inputs = { String.valueOf(currentUserId), String.valueOf(listingId) };
         esql.executeUpdate("INSERT INTO saves (user_id, listing_id, date_saved) " +
                            "VALUES (CAST(? AS INTEGER), CAST(? AS INTEGER), CURRENT_DATE)", inputs);
         System.out.println("Success: listing " + listingId + " saved.");
      }catch(NumberFormatException e){
         System.out.println("Error: listing ID must be a number.");
      }catch(SQLException e){
         if (e.getMessage().contains("duplicate key"))
            System.out.println("Error: you already saved that listing.");
         else if (e.getMessage().contains("foreign key"))
            System.out.println("Error: that listing doesn't exist.");
         else
            System.out.println("Error: " + e.getMessage());
      }catch(Exception e){
         System.out.println("Error: " + e.getMessage());
      }
   }//end SaveListing

   // Show every listing the logged-in user has saved, with car details.
   public static void ViewSavedListings(VeriAuto esql){
      try{
         String query = "SELECT L.listing_id, V.year, V.make, V.model, L.asking_price, L.status, S.date_saved " +
                        "FROM saves S " +
                        "JOIN listing L ON L.listing_id = S.listing_id " +
                        "JOIN vehicle V ON V.vin = L.vin " +
                        "WHERE S.user_id = CAST(? AS INTEGER) " +
                        "ORDER BY S.date_saved DESC";

         int rowCount = esql.executeQuery(query, String.valueOf(currentUserId));
         System.out.println ("total row(s): " + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
   }//end ViewSavedListings

   // Search active listings by make/model, max price, and max mileage.
   // Any filter left blank is skipped.
   public static void SearchCars(VeriAuto esql){
      try{
         System.out.print("\tMake or model (Enter to skip): ");
         String term = in.readLine().trim();
         System.out.print("\tMax price (Enter to skip): ");
         String maxPrice = in.readLine().trim();
         System.out.print("\tMax mileage (Enter to skip): ");
         String maxMiles = in.readLine().trim();

         // blank filters become "match everything" values
         String pattern = "%" + term + "%";
         if (maxPrice.isEmpty()) maxPrice = "99999999";
         if (maxMiles.isEmpty()) maxMiles = "2147483647";
         Double.parseDouble(maxPrice);   // checks they're numbers
         Integer.parseInt(maxMiles);

         String query = "SELECT L.listing_id, V.year, V.make, V.model, L.asking_price, L.mileage " +
                        "FROM listing L JOIN vehicle V ON V.vin = L.vin " +
                        "WHERE L.status = 'active' " +
                        "AND (LOWER(V.make) LIKE LOWER(?) OR LOWER(V.model) LIKE LOWER(?)) " +
                        "AND L.asking_price <= CAST(? AS NUMERIC) " +
                        "AND L.mileage <= CAST(? AS INTEGER) " +
                        "ORDER BY L.asking_price LIMIT 200";

         String[] inputs = { pattern, pattern, maxPrice, maxMiles };
         int rowCount = esql.executeQuery(query, inputs);

         if (rowCount == 0) System.out.println("No cars match your search.");
         else System.out.println ("total row(s): " + rowCount);
      }catch(NumberFormatException e){
         System.out.println("Error: price and mileage must be numbers.");
      }catch(SQLException e){
         System.out.println("Error: " + e.getMessage());
      }catch(Exception e){
         System.out.println("Error: " + e.getMessage());
      }
   }//end SearchCars

   // Flag (report) an active listing that isn't the user's own.
   // INSERT ... SELECT only inserts if the listing is active and not theirs.
   public static void FlagListing(VeriAuto esql){
      try{
         System.out.print("\tListing ID to report: ");
         int listingId = Integer.parseInt(in.readLine().trim());
         System.out.print("\tReason: ");
         String reason = in.readLine().trim();
         if (reason.isEmpty()){
            System.out.println("Error: please give a reason.");
            return;
         }

         String sql = "INSERT INTO flags (user_id, listing_id, reason, date_flagged, review_status) " +
                      "SELECT CAST(? AS INTEGER), L.listing_id, ?, CURRENT_DATE, 'pending' " +
                      "FROM listing L " +
                      "WHERE L.listing_id = CAST(? AS INTEGER) " +
                      "AND L.status = 'active' " +
                      "AND L.seller_id <> CAST(? AS INTEGER)";
         String uid = String.valueOf(currentUserId);
         String[] inputs = { uid, reason, String.valueOf(listingId), uid };
         int rows = esql.executeUpdate(sql, inputs);

         if (rows == 0)
            System.out.println("Error: you can only report active listings that aren't yours.");
         else
            System.out.println("Success: listing " + listingId + " reported. A moderator will review it.");
      }catch(NumberFormatException e){
         System.out.println("Error: listing ID must be a number.");
      }catch(SQLException e){
         if (e.getMessage().contains("duplicate key"))
            System.out.println("Error: you already reported that listing.");
         else
            System.out.println("Error: " + e.getMessage());
      }catch(Exception e){
         System.out.println("Error: " + e.getMessage());
      }
   }//end FlagListing


   // Show the listings the logged-in user has reported, and their review status.
   public static void ViewMyFlags(VeriAuto esql){
      try{
         String query = "SELECT F.listing_id, V.make, V.model, F.reason, F.date_flagged, F.review_status " +
                        "FROM flags F " +
                        "JOIN listing L ON L.listing_id = F.listing_id " +
                        "JOIN vehicle V ON V.vin = L.vin " +
                        "WHERE F.user_id = CAST(? AS INTEGER) " +
                        "ORDER BY F.date_flagged DESC";

         int rowCount = esql.executeQuery(query, String.valueOf(currentUserId));
         if (rowCount == 0) System.out.println("You haven't reported any listings.");
         else System.out.println ("total row(s): " + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
   }//end ViewMyFlags
   

   public static void MarkListingSold(VeriAuto esql){
      try{
         // 1. show the user's active listings so they know the ids
         String query =
            "SELECT L.listing_id, V.make, V.model, V.year, L.asking_price " +
            "FROM listing L, vehicle V " +
            "WHERE L.vin = V.vin AND L.status = 'active' " +
            "AND L.seller_id = CAST(? AS INTEGER) " +
            "ORDER BY L.listing_id";
         int count = esql.executeQuery(query, String.valueOf(currentUserId));
         if (count == 0) {
            System.out.println("You have no active listings.");
            return;
         }

         // 2. ask which one sold
         System.out.print("\tEnter listing id to mark as sold: ");
         String listingId = in.readLine().trim();

         // 3. update only if it's theirs and still active
         String sql =
            "UPDATE listing SET status = 'sold' " +
            "WHERE listing_id = CAST(? AS INTEGER) " +
            "AND seller_id = CAST(? AS INTEGER) " +
            "AND status = 'active'";
         String[] inputs = { listingId, String.valueOf(currentUserId) };
         int rows = esql.executeUpdate(sql, inputs);

         if (rows == 0)
            System.out.println("Error: that listing isn't one of your active listings.");
         else
            System.out.println("Listing " + listingId + " marked as sold.");
      }catch(Exception e){
         System.err.println(e.getMessage());
      }
   }//end MarkListingSold
}//end VeriAuto