/*
 * VeriAuto
 */

import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.PreparedStatement;

public class VeriAuto {

   private Connection _connection = null;

   static BufferedReader in = new BufferedReader(
                                new InputStreamReader(System.in));

   static int currentUserId = -1;

   // Connects to the PostgreSQL database using the supplied connection details
   public VeriAuto (String dbname, String dbport, String user, String passwd) throws SQLException {

      System.out.print("Connecting to database...");
      try{
         String url = "jdbc:postgresql://localhost:" + dbport + "/" + dbname;
         System.out.println ("Connection URL: " + url + "\n");

         this._connection = DriverManager.getConnection(url, user, passwd);
         System.out.println("Done");
      }catch (Exception e){
         System.err.println("Error - Unable to Connect to Database: " + e.getMessage() );
         System.out.println("Make sure you started postgres on this machine");
         System.exit(-1);
      }
   }

   // Runs a SELECT without user input, prints its results, and returns the row count
   public int executeQuery (String query) throws SQLException {
      Statement stmt = this._connection.createStatement ();

      ResultSet rs = stmt.executeQuery (query);

      int rowCount = printResult(rs);
      stmt.close ();
      return rowCount;
   }

   // Runs a SELECT with one user value using PreparedStatement and prints the results
   public int executeQuery (String query, String input) throws SQLException {
      PreparedStatement stmt = this._connection.prepareStatement (query);
      stmt.setString (1, input);

      ResultSet rs = stmt.executeQuery ();

      int rowCount = printResult(rs);
      stmt.close ();
      return rowCount;
   }

   // Runs a SELECT with several user values using PreparedStatement and prints the results
   public int executeQuery (String query, String[] inputs) throws SQLException {
      PreparedStatement stmt = this._connection.prepareStatement (query);
      for (int i = 0; i < inputs.length; i++)
         stmt.setString (i + 1, inputs[i]);

      ResultSet rs = stmt.executeQuery ();
      int rowCount = printResult(rs);
      stmt.close ();
      return rowCount;
   }

   // Runs a parameterized INSERT, UPDATE, or DELETE and returns the number of changed rows
   public int executeUpdate (String sql, String[] inputs) throws SQLException {
      PreparedStatement stmt = this._connection.prepareStatement (sql);
      for (int i = 0; i < inputs.length; i++)
         stmt.setString (i + 1, inputs[i]);

      int rows = stmt.executeUpdate ();
      stmt.close ();
      return rows;
   }

   // Prints column headings and result rows, then returns the number of rows printed
   private int printResult (ResultSet rs) throws SQLException {

      ResultSetMetaData rsmd = rs.getMetaData ();
      int numCol = rsmd.getColumnCount ();
      int rowCount = 0;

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
      }
      return rowCount;
   }

   // Closes the database connection when the application exits
   public void cleanup(){
      try{
         if (this._connection != null){
            this._connection.close ();
         }
      }catch (SQLException e){
      }
   }

   // Connects to the database, runs the login and main menus, and disconnects on exit
   public static void main (String[] args) {
      if (args.length != 3) {
         System.err.println (
            "Usage: " +
            "java [-classpath <classpath>] " +
            VeriAuto.class.getName () +
            " <dbname> <port> <user>");
         return;
      }

      Greeting();
      VeriAuto esql = null;
      try{
         Class.forName ("org.postgresql.Driver").newInstance ();
         String dbname = args[0];
         String dbport = args[1];
         String user = args[2];
         esql = new VeriAuto (dbname, dbport, user, "");
         while (currentUserId == -1){
            System.out.println("\n1. Log in with your email");
            System.out.println("2. Create an account");
            System.out.println("0. EXIT");
            switch (readChoice()){
               case 1: Login(esql); break;
               case 2: CreateAccount(esql); break;
               case 0: return;
               default: System.out.println("Try again"); break;
            }
         }

         boolean keepon = true;
         while(keepon) {
            System.out.println("\n----------------------------------------");
            System.out.println("MAIN MENU");
            System.out.println("----------------------------------------");
            System.out.println("1. Create a listing");
            System.out.println("2. Search cars (make/model, price, mileage)");
            System.out.println("3. Mark my listing sold");
            System.out.println("4. Delete a record");
            System.out.println("5. Find cars by color");
            System.out.println("6. Find Clean Cars (No Accidents)");
            System.out.println("7. Save a listing");
            System.out.println("8. View my saved listings");
            System.out.println("9. View my reports");
            System.out.println("10. Report a listing");
            System.out.println("11. Listing summary by make and model");
            System.out.println("12. View listing details");
            System.out.println("0. EXIT");
            System.out.println("----------------------------------------");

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
               case 11: ListingSummary(esql); break;
               case 12: ViewListingDetails(esql); break;
               case 0: keepon = false; break;
               default : System.out.println("Unrecognized choice!"); break;
            }
         }
      }catch(Exception e) {
         System.err.println (e.getMessage ());
      }finally{
         try{
            if(esql != null) {
               System.out.print("Disconnecting from database...");
               esql.cleanup ();
               System.out.println("Done\n\nBye !");
            }
         }catch (Exception e) {
         }
      }
   }

   // Displays the application welcome banner
   public static void Greeting(){
      System.out.println(
         "\n\n*******************************************************\n" +
         "                VeriAuto User Interface                \n" +
         "*******************************************************\n");
   }

   // Reads a menu choice and keeps asking until the user enters a whole number
   public static int readChoice() {
      int input;
      do {
         System.out.print("Please make your choice: ");
         try {
            input = Integer.parseInt(in.readLine());
            break;
         }catch (Exception e) {
            System.out.println("Your input is invalid!");
            continue;
         }
      }while (true);
      return input;
   }

   // Creates a vehicle, an active listing, and a supporting record in one transaction
   public static void InsertRecords(VeriAuto esql){
      System.out.println("\n----------------------------------------");
      System.out.println("CREATE A LISTING");
      System.out.println("----------------------------------------");

      try{
         System.out.print("VIN (17 characters): ");
         String vin = in.readLine().trim().toUpperCase();

         if (vin.length() != 17){
            System.out.println("VIN must contain 17 characters.");
            return;
         }

         PreparedStatement stmt = esql._connection.prepareStatement(
            "SELECT vin FROM vehicle WHERE vin = ?");
         stmt.setString(1, vin);
         ResultSet rs = stmt.executeQuery();
         boolean exists = rs.next();
         stmt.close();

         if (exists){
            System.out.println("That vehicle already exists.");
            return;
         }

         System.out.print("Make: ");
         String make = in.readLine().trim();

         System.out.print("Model: ");
         String model = in.readLine().trim();

         System.out.print("Year: ");
         String year = in.readLine().trim();

         System.out.print("Color: ");
         String color = in.readLine().trim();

         System.out.print("Engine: ");
         String engine = in.readLine().trim();

         System.out.print("Title status: ");
         String title = in.readLine().trim().toLowerCase();

         System.out.print("Frame damage (true or false): ");
         String damage = in.readLine().trim().toLowerCase();

         System.out.print("Asking price: ");
         String price = in.readLine().trim().replace(",", "");

         System.out.print("Mileage: ");
         String mileage = in.readLine().trim().replace(",", "");

         System.out.print("Description (Enter to skip): ");
         String description = in.readLine().trim();

         if (make.isEmpty() || model.isEmpty() || color.isEmpty() ||
             engine.isEmpty() || title.isEmpty() || price.isEmpty()){
            System.out.println("Required information cannot be blank.");
            return;
         }

         int vehicleYear = Integer.parseInt(year);
         int listingMileage = Integer.parseInt(mileage);

         if (vehicleYear < 1000 || vehicleYear > 9999 || listingMileage < 0){
            System.out.println("Enter a four-digit year and nonnegative mileage.");
            return;
         }

         if (!damage.equals("true") && !damage.equals("false")){
            System.out.println("Frame damage must be true or false.");
            return;
         }

         System.out.println("\nA supporting record is required.");
         System.out.println("1. Add a service record");
         System.out.println("2. Add a history report");
         System.out.println("0. Cancel");
         int choice = readChoice();

         if (choice != 1 && choice != 2){
            System.out.println("Listing canceled.");
            return;
         }

         // Keep the vehicle, listing, and supporting record together
         esql._connection.setAutoCommit(false);
         try{
            String vehicleSQL =
               "INSERT INTO vehicle " +
               "(vin, make, model, year, color, engine, title_status, frame_damage) " +
               "VALUES (?, ?, ?, CAST(? AS NUMERIC), ?, ?, ?, CAST(? AS BOOLEAN))";

            String[] vehicleInputs = {
               vin, make, model, year, color, engine, title, damage
            };
            esql.executeUpdate(vehicleSQL, vehicleInputs);

            stmt = esql._connection.prepareStatement(
               "SELECT MAX(listing_id) FROM listing");
            rs = stmt.executeQuery();
            rs.next();
            int listingId = rs.getInt(1) + 1;
            stmt.close();

            String listingSQL =
               "INSERT INTO listing " +
               "(listing_id, seller_id, vin, asking_price, mileage, " +
               "description, date_posted, status) " +
               "VALUES (CAST(? AS INTEGER), CAST(? AS INTEGER), ?, " +
               "CAST(? AS NUMERIC), CAST(? AS INTEGER), ?, CURRENT_DATE, 'active')";

            String[] listingInputs = {
               String.valueOf(listingId), String.valueOf(currentUserId),
               vin, price, mileage, description
            };
            esql.executeUpdate(listingSQL, listingInputs);

            // The selected function returns false if its input is invalid
            boolean added;
            if (choice == 1)
               added = AddServiceRecord(esql, vin, listingMileage);
            else
               added = AddHistoryReport(esql, vin, listingMileage);

            if (!added){
               esql._connection.rollback();
               System.out.println("Listing canceled. Nothing was saved.");
               return;
            }

            // The active listing is saved only after its supporting record
            esql._connection.commit();
            System.out.println("Success: listing " + listingId + " created.");
         }catch(Exception e){
            esql._connection.rollback();
            throw e;
         }finally{
            esql._connection.setAutoCommit(true);
         }
      }catch(Exception e){
         System.out.println("Listing was not created: " + e.getMessage());
      }
   }

   // Inserts a service record for a VIN(returns false for invalid input)
   public static boolean AddServiceRecord(VeriAuto esql, String vin, int listingMileage) throws Exception {

      System.out.println("\n----------------------------------------");
      System.out.println("ADD SERVICE RECORD");
      System.out.println("----------------------------------------");

      System.out.print("Service date (YYYY-MM-DD): ");
      String date = in.readLine().trim();

      System.out.print("Mileage at service: ");
      String mileage = in.readLine().trim().replace(",", "");

      System.out.print("Service description: ");
      String description = in.readLine().trim();

      if (date.isEmpty() || description.isEmpty()){
         System.out.println("Service date and description are required.");
         return false;
      }

      int serviceMileage = Integer.parseInt(mileage);
      if (serviceMileage < 0 || serviceMileage > listingMileage){
         System.out.println("Service mileage must be between 0 and listing mileage.");
         return false;
      }

      PreparedStatement stmt = esql._connection.prepareStatement(
         "SELECT MAX(record_id) FROM service_record");
      ResultSet rs = stmt.executeQuery();
      rs.next();
      int recordId = rs.getInt(1) + 1;
      stmt.close();

      String sql =
         "INSERT INTO service_record " +
         "(record_id, vin, added_by, service_date, " +
         "mileage_at_service, service_description) " +
         "VALUES (CAST(? AS INTEGER), ?, CAST(? AS INTEGER), " +
         "CAST(? AS DATE), CAST(? AS INTEGER), ?)";

      String[] inputs = {
         String.valueOf(recordId), vin, String.valueOf(currentUserId),
         date, mileage, description
      };
      esql.executeUpdate(sql, inputs);
      return true;
   }

   // Inserts a history report for a VIN after checking its owner count, mileage, dates
   public static boolean AddHistoryReport(VeriAuto esql, String vin, int listingMileage) throws Exception {

      System.out.println("\n----------------------------------------");
      System.out.println("ADD HISTORY REPORT");
      System.out.println("----------------------------------------");

      System.out.print("Provider: ");
      String provider = in.readLine().trim();

      System.out.print("Report date (YYYY-MM-DD): ");
      String reportDate = in.readLine().trim();

      System.out.print("Accident reported (true or false): ");
      String accident = in.readLine().trim().toLowerCase();

      System.out.print("Number of owners: ");
      String owners = in.readLine().trim();

      System.out.print("Personal use only (true or false): ");
      String personalUse = in.readLine().trim().toLowerCase();

      System.out.print("Last recorded mileage: ");
      String mileage = in.readLine().trim().replace(",", "");

      System.out.print("Date mileage was recorded (YYYY-MM-DD): ");
      String mileageDate = in.readLine().trim();

      if (provider.isEmpty() || reportDate.isEmpty() || mileageDate.isEmpty()){
         System.out.println("Provider and both dates are required.");
         return false;
      }

      if ((!accident.equals("true") && !accident.equals("false")) ||
          (!personalUse.equals("true") && !personalUse.equals("false"))){
         System.out.println("Accident and personal use answers must be true or false.");
         return false;
      }

      int ownerCount = Integer.parseInt(owners);
      int recordedMileage = Integer.parseInt(mileage);

      if (ownerCount < 1){
         System.out.println("Owner count must be at least 1.");
         return false;
      }

      if (recordedMileage < 0 || recordedMileage > listingMileage){
         System.out.println("Recorded mileage must be between 0 and listing mileage.");
         return false;
      }

      java.sql.Date reportDay = java.sql.Date.valueOf(reportDate);
      java.sql.Date mileageDay = java.sql.Date.valueOf(mileageDate);

      if (mileageDay.after(reportDay)){
         System.out.println("Mileage date cannot be after the report date.");
         return false;
      }

      PreparedStatement stmt = esql._connection.prepareStatement(
         "SELECT MAX(report_id) FROM vehicle_history_report");
      ResultSet rs = stmt.executeQuery();
      rs.next();
      int reportId = rs.getInt(1) + 1;
      stmt.close();

      String sql =
         "INSERT INTO vehicle_history_report " +
         "(report_id, vin, uploaded_by, provider, report_date, " +
         "accident_reported, owner_count, personal_use_only, " +
         "last_recorded_mileage, lastmileage_recorded_date) " +
         "VALUES (CAST(? AS INTEGER), ?, CAST(? AS INTEGER), ?, " +
         "CAST(? AS DATE), CAST(? AS BOOLEAN), CAST(? AS INTEGER), " +
         "CAST(? AS BOOLEAN), CAST(? AS INTEGER), CAST(? AS DATE))";

      String[] inputs = {
         String.valueOf(reportId), vin, String.valueOf(currentUserId),
         provider, reportDate, accident, owners, personalUse, mileage, mileageDate
      };
      esql.executeUpdate(sql, inputs);
      return true;
   }

   // Deletes an owned listing or a saved listing entry
   public static void DeleteRecords(VeriAuto esql){
      System.out.println("\n----------------------------------------");
      System.out.println("DELETE A RECORD");
      System.out.println("----------------------------------------");
      System.out.println("1. Delete my listing");
      System.out.println("2. Unsave a listing");
      System.out.println("0. Cancel");

      int choice = readChoice();
      if (choice == 0) return;

      if (choice != 1 && choice != 2){
         System.out.println("Unrecognized choice.");
         return;
      }

      try{
         String userId = String.valueOf(currentUserId);
         String query;

         if (choice == 1){
            query =
               "SELECT L.listing_id, V.make, V.model, L.asking_price, L.status " +
               "FROM listing L JOIN vehicle V ON L.vin = V.vin " +
               "WHERE L.seller_id = CAST(? AS INTEGER) " +
               "ORDER BY L.listing_id";
         }else{
            query =
               "SELECT L.listing_id, V.make, V.model, L.asking_price, L.status " +
               "FROM saves S " +
               "JOIN listing L ON S.listing_id = L.listing_id " +
               "JOIN vehicle V ON L.vin = V.vin " +
               "WHERE S.user_id = CAST(? AS INTEGER) " +
               "ORDER BY L.listing_id";
         }

         int count = esql.executeQuery(query, userId);
         if (count == 0){
            System.out.println("You have no records to delete here.");
            return;
         }

         System.out.print("Enter listing ID (0 to cancel): ");
         int listingId = Integer.parseInt(in.readLine().trim());
         if (listingId == 0) return;

         String sql;
         if (choice == 1){
            // The seller check prevents deleting another user's listing
            sql =
               "DELETE FROM listing " +
               "WHERE listing_id = CAST(? AS INTEGER) " +
               "AND seller_id = CAST(? AS INTEGER)";
         }else{
            // Delete only this user's save, not the listing itself
            sql =
               "DELETE FROM saves " +
               "WHERE listing_id = CAST(? AS INTEGER) " +
               "AND user_id = CAST(? AS INTEGER)";
         }

         String[] inputs = {
            String.valueOf(listingId), userId
         };
         int rows = esql.executeUpdate(sql, inputs);

         if (rows == 0)
            System.out.println("No matching record belongs to your account.");
         else if (choice == 1)
            System.out.println("Listing deleted. Vehicle and history records were kept.");
         else
            System.out.println("Listing removed from your saved listings.");

      }catch(NumberFormatException e){
         System.out.println("Error: listing ID must be a whole number.");
      }catch(SQLException e){
         // PostgreSQL error 23503 means a foreign key prevents deletion
         if ("23503".equals(e.getSQLState()))
            System.out.println(
               "Cannot delete this listing because saves or flags still reference it.");
         else
            System.out.println("Error: " + e.getMessage());
      }catch(Exception e){
         System.out.println("Error: " + e.getMessage());
      }
   }

   // Displays vehicles matching the entered color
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
   }

   // Finds active listings with clean titles, no frame damage, and reports showing no reported accidents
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
   }

   // Checks account information and email availability
   public static void CreateAccount(VeriAuto esql){
      try{
         //Like Lab 6
         System.out.print("First name: ");
         String firstName = in.readLine().trim();
         System.out.print("Last name: ");
         String lastName = in.readLine().trim();
         System.out.print("Email: ");
         String email = in.readLine().trim().toLowerCase();
         System.out.print("Phone (Enter to skip): ");
         String phone = in.readLine().trim();

         if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()){
            System.out.println("Error: first name, last name, and email are required.");
            return;
         }

         // Check email the same way as login ignoring upper or lowercase
         PreparedStatement stmt = esql._connection.prepareStatement(
            "SELECT user_id FROM users WHERE LOWER(email) = ?");
         stmt.setString(1, email);
         ResultSet rs = stmt.executeQuery();
         boolean emailExists = rs.next();
         stmt.close();
         if (emailExists){
            System.out.println("An account with that email already exists. Please log in.");
            return;
         }

         stmt = esql._connection.prepareStatement(
            "SELECT MAX(user_id) FROM users");
         rs = stmt.executeQuery();
         rs.next();

         // getInt returns 0 when MAX is NULL because the table is empty
         int newUserId = rs.getInt(1) + 1;
         stmt.close();

         String sql =
            "INSERT INTO users (user_id, first_name, last_name, email, phone) " +
            "VALUES (CAST(? AS INTEGER), ?, ?, ?, ?)";

         if (phone.isEmpty()) phone = null;

         String[] inputs = {
            String.valueOf(newUserId), firstName, lastName, email, phone
         };
         esql.executeUpdate(sql, inputs);
         System.out.println("Account created! Choose Log in and enter your email.");
      }catch(Exception e){
         System.out.println("Error: " + e.getMessage());
      }
   }

   // Looks up an email and remembers the matching user ID for later actions
   public static void Login(VeriAuto esql){
      {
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
   }

   // Saves a listing for the logged-in user and handles duplicate or nonexistent listing errors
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
   }

   // Displays the logged-in user's saved listings with vehicle details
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
   }

   // Searches active listings by optional make/model, price, and mileage filters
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
         Double.parseDouble(maxPrice);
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
   }

   // Reports an active listing belonging to another seller using the entered reason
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
   }

   // Displays the logged-in user's submitted flags and their review status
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
   }

   // Shows the user's active listings and marks a selected owned listing as sold
   public static void MarkListingSold(VeriAuto esql){
      try{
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

         System.out.print("\tEnter listing id to mark as sold: ");
         String listingId = in.readLine().trim();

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
   }

 // Shows active listing counts and average prices by make
   public static void ListingSummary(VeriAuto esql){
      System.out.println("\n----------------------------------------");
      System.out.println("ACTIVE LISTINGS BY MAKE AND MODEL");
      System.out.println("----------------------------------------");

      try{
         String query =
            "SELECT V.make, V.model, COUNT(*) AS listing_count, " +
            "ROUND(AVG(L.asking_price), 2) AS average_price " +
            "FROM listing L JOIN vehicle V ON L.vin = V.vin " +
            "WHERE L.status = 'active' " +
            "GROUP BY V.make, V.model " +
            "ORDER BY average_price DESC";

         int count = esql.executeQuery(query);

         if (count == 0)
            System.out.println("No active listings found.");
      }catch(Exception e){
         System.out.println("Error: " + e.getMessage());
      }
   }
      //View Listing Details
   public static void ViewListingDetails(VeriAuto esql){
      System.out.println("\n----------------------------------------");
      System.out.println("VIEW LISTING DETAILS");
      System.out.println("----------------------------------------");

      try{
         System.out.print("Listing ID: ");
         int listingId = Integer.parseInt(in.readLine().trim());
         String input = String.valueOf(listingId);

         // Retrieve the listing, vehicle, and seller information
         String query =
            "SELECT L.listing_id, L.status, L.asking_price, L.mileage, " +
            "L.date_posted, L.description, " +
            "V.vin, V.make, V.model, V.year, V.color, V.engine, " +
            "V.title_status, V.frame_damage, " +
            "U.first_name, U.last_name, U.email, U.phone " +
            "FROM listing L " +
            "JOIN vehicle V ON L.vin = V.vin " +
            "JOIN users U ON L.seller_id = U.user_id " +
            "WHERE L.listing_id = CAST(? AS INTEGER)";

         int count = esql.executeDetails(query, input);

         if (count == 0){
            System.out.println("No listing found with that ID.");
            return;
         }

         System.out.println("\n----------------------------------------");
         System.out.println("SERVICE RECORDS");
         System.out.println("----------------------------------------");

         // Find records using the VIN associated with this listing
         query =
            "SELECT record_id, service_date, mileage_at_service, " +
            "service_description " +
            "FROM service_record " +
            "WHERE vin = (SELECT vin FROM listing " +
            "             WHERE listing_id = CAST(? AS INTEGER)) " +
            "ORDER BY service_date DESC, record_id DESC";

         count = esql.executeDetails(query, input);

         if (count == 0)
            System.out.println("No service records available.");

         System.out.println("\n----------------------------------------");
         System.out.println("VEHICLE HISTORY REPORTS");
         System.out.println("----------------------------------------");

         query =
            "SELECT report_id, provider, report_date, accident_reported, " +
            "owner_count, personal_use_only, last_recorded_mileage, " +
            "lastmileage_recorded_date " +
            "FROM vehicle_history_report " +
            "WHERE vin = (SELECT vin FROM listing " +
            "             WHERE listing_id = CAST(? AS INTEGER)) " +
            "ORDER BY report_date DESC, report_id DESC";

         count = esql.executeDetails(query, input);

         if (count == 0)
            System.out.println("No history reports available.");

      }catch(NumberFormatException e){
         System.out.println("Error: listing ID must be a whole number.");
      }catch(Exception e){
         System.out.println("Error: " + e.getMessage());
      }
   }
      //Helps format printed records on a new line
   public int executeDetails(String query, String input) throws SQLException {
      PreparedStatement stmt = _connection.prepareStatement(query);
      stmt.setString(1, input);

      ResultSet rs = stmt.executeQuery();
      ResultSetMetaData columns = rs.getMetaData();
      int count = 0;

      while (rs.next()){
         for (int i = 1; i <= columns.getColumnCount(); i++){
            System.out.println(
               columns.getColumnName(i) + ": " + rs.getString(i));
         }

         System.out.println("----------------------------------------");
         count++;
      }

      stmt.close();
      return count;
   }
}
