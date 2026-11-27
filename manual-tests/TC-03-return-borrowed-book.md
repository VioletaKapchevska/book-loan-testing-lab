# TC-03-return-borrowed-book.md

**Preconditions**
- The borrowing form is open
- The catalog shows 0 available copies of Dune.
- Active loans shows 1 entry of Dune with loan period of 7 days 

**Test Data**
- Book - Dune 
- Loan period - 7 days

**Steps**
- find the entry for Dune in Active Loans section
- click return button on that entry

**Expected result**
- The message "Book returned" appears
- The Dune entry from Active loans disappears
- Number of available copies of Dune changes from 0 to 1

**Actual result**
- The message "Book returned" appeared 
- The Dune entry from Active loans disappeared 
- Number of available copies of Dune changed from 0 to 1

**Status** - Pass
