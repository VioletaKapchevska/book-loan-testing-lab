import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.openqa.selenium.support.ui.Select;


 class BookLoanTest {
     //TC-01
     @Test
     void borrowsAvailableDuneForSevenDays(){
         WebDriver driver = new ChromeDriver();
         try{
             driver.get("http://127.0.0.1:8086");

             Select bookDropdown = new Select(driver.findElement(By.id("book")));
             bookDropdown.selectByVisibleText("Dune"); //select Dune from the dropdown menu
             driver.findElement(By.id("days")).sendKeys("7"); //fill 7 in the loan period field
             driver.findElement(By.id("borrow")).click(); //click "borrow"

             String actMsg = driver.findElement(By.id("success-message")).getText();
             assertEquals("Book borrowed", actMsg);

             //active loans
             String activeLoans = driver.findElement(By.id("loans")).getText();
             assertTrue(activeLoans.contains("Dune — 7 days"),"Active loans should show Dune for 7 days");

             //catalog - number of copies
             String catalogAfter = driver.findElement(By.id("catalog")).getText();
             assertTrue(catalogAfter.contains("Dune — 0 available"),"Dune should have 0 available copies after borrowing");

         }finally {
             driver.quit();
         }

     }
     // TC-02
     @Test
     void rejectsBorrowingWhenDuneIsUnavailable(){
         WebDriver driver = new ChromeDriver();
         try{
             driver.get("http://127.0.0.1:8086");

             Select bookDropdown = new Select(driver.findElement(By.id("book")));
             bookDropdown.selectByVisibleText("Dune"); //select Dune from the dropdown menu
             driver.findElement(By.id("days")).sendKeys("7"); //fill 7 in the loan period field
             driver.findElement(By.id("borrow")).click(); //click "borrow"

             String actMsg = driver.findElement(By.id("error-message")).getText();
             assertEquals("No copies available", actMsg);

             //active loans
             String activeLoans = driver.findElement(By.id("loans")).getText();
             assertTrue(activeLoans.contains("Dune — 7 days"),"Active loans should show Dune for 7 days");

             //catalog - number of copies
             String catalogAfter = driver.findElement(By.id("catalog")).getText();
             assertTrue(catalogAfter.contains("Dune — 0 available"),"Dune should have 0 available copies after borrowing");

             //no new entry added in catalog section
             int duneLoanCount = 0;
             for(WebElement loan: driver.findElements(By.cssSelector("#loans li"))) {
                   if(loan.getText().contains("Dune — ")){
                       duneLoanCount++;
                   }
             }
             assertEquals(1,duneLoanCount);

         }finally {
             driver.quit();
         }
     }
     //TC-03
     @Test
     void returnsBorrowedDune(){
         WebDriver driver = new ChromeDriver();
         try{
             driver.get("http://127.0.0.1:8086");
             //click the return button on Dune entry in Active loans
             boolean duneFound = false;

             for (WebElement loan : driver.findElements(By.cssSelector("#loans li"))) {
                 if (loan.getText().startsWith("Dune — ")) {
                     duneFound = true;
                     loan.findElement(By.tagName("button")).click();
                     break;
                 }
             }
             assertTrue(duneFound,"Dune must be in Active loans before clicking Return");
             //return msg
             WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
             String actMsg = wait.until(
                     ExpectedConditions.visibilityOfElementLocated(By.id("success-message"))
             ).getText();
             assertEquals("Book returned", actMsg);
             //number of availabl copies of Dune
             String catalogAfter = driver.findElement(By.id("catalog")).getText();
             assertTrue(catalogAfter.contains("Dune — 1 available"),"Dune should have 1 available copy after borrowing");
             //Dune entry in Active loans should disappear
             int duneLoanCount = 0;
             for(WebElement loan: driver.findElements(By.cssSelector("#loans li"))) {
                 if(loan.getText().contains("Dune — ")){
                     duneLoanCount++;
                 }
             }
             assertEquals(0,duneLoanCount);
         }finally {
             driver.quit();
         }
     }
}
