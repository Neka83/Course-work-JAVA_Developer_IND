package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private static final Logger logger =
            LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    // 🔹 РЕГУЛЯРНОЕ ВЫРАЖЕНИЕ (из задания)
    private static final Pattern MESSAGE_PATTERN =
            Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)");

    @Autowired
    private TelegramBot telegramBot;

    // 🔹 ВОТ СЮДА ВСТАВЛЯЕТСЯ repository
    @Autowired
    private NotificationTaskRepository repository;

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {

        updates.forEach(update -> {

            if (update.message() == null || update.message().text() == null) {
                return;
            }

            String text = update.message().text();
            Long chatId = update.message().chat().id();

            logger.info("Получено сообщение: {}", text);

            Matcher matcher = MESSAGE_PATTERN.matcher(text);

            // Проверяем, подходит ли сообщение под формат
            if (matcher.matches()) {

                String dateTimeString = matcher.group(1); // 01.01.2022 20:00
                String message = matcher.group(3);        // текст напоминания

                LocalDateTime dateTime = LocalDateTime.parse(
                        dateTimeString,
                        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
                );

                // Создаём сущность
                NotificationTask task = new NotificationTask();
                task.setChatId(chatId);
                task.setMessage(message);
                task.setDateTime(dateTime);

                // Сохраняем в БД
                repository.save(task);

                logger.info("Напоминание сохранено в БД");

            } else {
                logger.info("Сообщение не соответствует формату");
            }
        });

        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }
}