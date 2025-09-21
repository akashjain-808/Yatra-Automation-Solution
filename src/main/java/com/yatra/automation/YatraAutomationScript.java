package com.yatra.automation;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class YatraAutomationScript {
		public static void main(String[] args) throws InterruptedException
		{
			ChromeOptions chromeOptions =  new ChromeOptions();
			chromeOptions.addArguments("--disable-notifications");		
			
			//Step 1 Launch the browser
			WebDriver wd = new ChromeDriver(chromeOptions);
			WebDriverWait wait = new WebDriverWait(wd, Duration.ofSeconds(20)); //to synchronize the code
			
			// Step 2 Load the page
			wd.get("https://www.yatra.com");
			
			//Maximize
			wd.manage().window().maximize();   //method chaining
			
			By popup = By.xpath("//div[contains(@class,\"style_popup\")][1]");
			try 
			{
				 WebElement popupElement = wait.until(ExpectedConditions.visibilityOfElementLocated(popup));
				 WebElement closePopup = popupElement.findElement(By.xpath("//img[@alt=\"cross\"][1]"));
				 closePopup.click();
	        }
			
			catch(TimeoutException e)
			{
				System.out.println("Popup not shown on the screen");
			}
			 
			//Locators---> By class
			//Why dn't we create an object of By class - it's abstract and all the methods are static in nature
			By departureDateButtonLocator = By.xpath("//div[@aria-label=\"Departure Date inputbox\" and @role = \"button\"]");
			
			WebElement departureDateButton =  wait.until(ExpectedConditions.elementToBeClickable(departureDateButtonLocator)); // this same by removing findelement.
			
			//WebElement departureDateButton = wd.findElement(departureDateButtonLocator);
			
			departureDateButton.click();
			
			WebElement currentMonth = selectTheMonthFromCalender(wait, 0);
			WebElement nextMonth = selectTheMonthFromCalender(wait, 1);

			Thread.sleep(2000);
			
			String curentmonthLowestPrice = getMeLowestPrice(currentMonth);
			String nextmonthLowestPrice = getMeLowestPrice(nextMonth);
			System.out.println(curentmonthLowestPrice);
			System.out.println(nextmonthLowestPrice);
			
			compareTwoMonthsPrices(curentmonthLowestPrice,nextmonthLowestPrice);

			
		}

		private static String getMeLowestPrice(WebElement MonthWebElement) {
			By priceLocator = By.xpath(".//span[contains(@class,\"custom-day-content\")]");
			List<WebElement> firstMonthPrice = MonthWebElement.findElements(priceLocator);
			
			int lowestPrice = Integer.MAX_VALUE;
			WebElement dateElement = null;
			
			for(WebElement price : firstMonthPrice)
			{
				//now find the lowest price
				String priceString = price.getText();
				
				if(priceString.length()>0)
				{
					priceString = priceString.replace("₹","").replace(",","");
					//System.out.println(priceString);
					int priceInt = Integer.parseInt(priceString);
					if(priceInt<lowestPrice)
					{
						lowestPrice = priceInt;
						dateElement = price;
					}
				}
				
			}
			
			WebElement date = dateElement.findElement(By.xpath(".//../.."));
			String result = date.getAttribute("aria-label")+"---Price Rs"+lowestPrice;
			return result;					
		}
		
		
		public static WebElement selectTheMonthFromCalender(WebDriverWait wait, int monthIndex)
		{
			By CalenderMonthLocator = By.xpath("//div[@class=\"react-datepicker__month-container\"]");
			
			//List<WebElement> MonthList = wd.findElements(CalenderMonthLocator);
			List<WebElement> MonthList = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(CalenderMonthLocator)); //synchronized
			
			WebElement monthCalenderWebElement = MonthList.get(monthIndex); //currentMonth
			return monthCalenderWebElement;
		}
		
		public static void compareTwoMonthsPrices(String currentMonthPrice,String nextMonthPrice)
		{
			int currentMonthRsIndex = currentMonthPrice.indexOf("Rs");
			int nextMonthRsIndex = nextMonthPrice.indexOf("Rs");
			
			String currentPrice = currentMonthPrice.substring(currentMonthRsIndex+2);
			String nextPrice = nextMonthPrice.substring(nextMonthRsIndex+2);
			
			int current = Integer.parseInt(currentPrice);
			int next = Integer.parseInt(nextPrice);

			
			if(current < next)
			{
				System.out.println("The lowest of the two months is : "+current );
			}
			else if(current == next)
			{
				System.out.println("Both a re same you can choose either as per your choice");

			}
			else
			{
				System.out.println("The lowest of the two months is : "+next );

			}
		}
}
