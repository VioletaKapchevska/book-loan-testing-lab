# TC-02-borrow-unavailable-book

**Preconditions**
- The borrowing form is open
- The catalog shows 0 available copies of Dune
- There is one entry of active loan for Dune

**Test Data**
- Book - Dune 
- Period loan - 7 

**Steps**
- Select Dune from the Book dropdown
- enter 7 in the Period loan field 
- Click Borrow

**expected result**
- The message "No copies available" appears on the screen
- Previous entry for Dune with loan period of 7 days appears in Active loans
- The number of available copies of Dune in the catalog stays 0

**actual result**
- The message "No copies available" appeared on the screen
- Previous entry for Dune with loan period of 7 days appeared in Active loans
- The number of available copies of Dune in the catalog stayed 0

**Status** - Pass

