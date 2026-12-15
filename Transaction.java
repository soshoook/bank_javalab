import java.time.LocalDateTime;

// одна запись журнала 
public record Transaction(
    long id,
    LocalDateTime time,
    String type,
    int fromId, int toId, // -1 если не применимо (напримерБ у пополнения нет "откуда")
    long amount,
    boolean success,
    String comment, // причина отказа (если он был)
    String thread // какой поток выполнял
)

{
    @Override 
    public String toString(){ // форматирует строку для файла
        return String.format("#%d [%s] %-8s from=%d to=%d amount=%d.%02d %s %s (%s)",
            id, time, type, fromId, toId, amount / 100, amount % 100,
            success ? "OK" : "FAIL", comment, thread);
    }
}