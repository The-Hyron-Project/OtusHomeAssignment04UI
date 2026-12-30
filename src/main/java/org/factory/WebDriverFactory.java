package org.factory;

import io.github.bonigarcia.wdm.WebDriverManager;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.exceptions.BrowserNotSupportedException;
import org.factory.settings.BrowserChromeOptions;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

/** Фабрика для создания настроенных экземпляров WebDriver. */
public class WebDriverFactory {

  private String browserName = System.getProperty("browser.name");

  /**
   * Создаёт и настраивает экземпляр WebDriver в соответствии с выбранным браузером.
   *
   * @return настроенный экземпляр WebDriver
   * @throws BrowserNotSupportedException если указанный браузер не поддерживается
   */
  public WebDriver create() {
    switch (browserName) {
      case "chrome": {
        ChromeOptions options = new ChromeOptions();

        // Стандартные W3C-настройки браузера (задаются на верхнем уровне)
        options.setBrowserVersion("120.0"); // или не указывать для последней версии

        // Специфичные опции Aerokube Moon
        Map<String, Object> moonOptions = new HashMap<>();
        moonOptions.put("enableVNC", true);                     // Включить просмотр экрана в UI
        moonOptions.put("enableVideo", false);                  // Запись видео сессии
        moonOptions.put("screenResolution", "1366x768");    // Разрешение виртуального экрана
        moonOptions.put("sessionTimeout", "5m");                // Таймаут бездействия (удобно для Debug)
        moonOptions.put("name", "MyLoginTest");                 // Имя теста в интерфейсе Moon
        moonOptions.put("labels", Map.of("env", "staging"));    // Произвольные метки (теги)
        moonOptions.put("env", List.of("LANG=ru_RU.UTF-8"));    // Переменные окружения в контейнере

        // Передаем блок опций в ChromeOptions
        options.setCapability("moon:options", moonOptions);
        options.addArguments("--window-size=1366,768");

        ;

        try {
          return new RemoteWebDriver(new URL("http://" + System.getProperty("moon.ip") + ":4444/wd/hub"), options);
        } catch (MalformedURLException e) {
          throw new RuntimeException(e);
        }
      }
      default:
        throw new BrowserNotSupportedException(browserName);
    }
  }
}
