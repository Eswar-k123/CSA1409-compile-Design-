package grammar;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Represents a grammar production rule: Head -> Body
 */
public class Production {
    private final int id;
    private final GrammarSymbol head;
    private final List<GrammarSymbol> body;

    public Production(int id, GrammarSymbol head, List<GrammarSymbol> body) {
        this.id = id;
        this.head = head;
        this.body = body != null ? new ArrayList<>(body) : new ArrayList<>();
    }

    public Production(int id, GrammarSymbol head, GrammarSymbol... symbols) {
        this(id, head, Arrays.asList(symbols));
    }

    public int getId() {
        return id;
    }

    public GrammarSymbol getHead() {
        return head;
    }

    public List<GrammarSymbol> getBody() {
        return body;
    }

    public boolean isEpsilonProduction() {
        return body.size() == 1 && body.get(0).isEpsilon();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Production that = (Production) o;
        return Objects.equals(head, that.head) && Objects.equals(body, that.body);
    }

    @Override
    public int hashCode() {
        return Objects.hash(head, body);
    }

    @Override
    public String toString() {
        String bodyStr = body.stream().map(GrammarSymbol::toString).collect(Collectors.joining(" "));
        return head.getName() + " -> " + bodyStr;
    }
}
