package grammar;

import java.util.*;

/**
 * Automates computation of FIRST and FOLLOW sets for any Grammar.
 */
public class FirstFollow {
    private final Grammar grammar;
    private final Map<GrammarSymbol, Set<GrammarSymbol>> firstSets;
    private final Map<GrammarSymbol, Set<GrammarSymbol>> followSets;

    public FirstFollow(Grammar grammar) {
        this.grammar = grammar;
        this.firstSets = new LinkedHashMap<>();
        this.followSets = new LinkedHashMap<>();
        computeFirstSets();
        computeFollowSets();
    }

    public Set<GrammarSymbol> getFirst(GrammarSymbol symbol) {
        return firstSets.getOrDefault(symbol, Collections.emptySet());
    }

    public Set<GrammarSymbol> getFollow(GrammarSymbol symbol) {
        return followSets.getOrDefault(symbol, Collections.emptySet());
    }

    public Map<GrammarSymbol, Set<GrammarSymbol>> getFirstSets() {
        return Collections.unmodifiableMap(firstSets);
    }

    public Map<GrammarSymbol, Set<GrammarSymbol>> getFollowSets() {
        return Collections.unmodifiableMap(followSets);
    }

    /**
     * Calculates FIRST set for a sequence of symbols α = X1 X2 ... Xk
     */
    public Set<GrammarSymbol> getFirstSequence(List<GrammarSymbol> sequence) {
        Set<GrammarSymbol> result = new LinkedHashSet<>();
        if (sequence == null || sequence.isEmpty()) {
            result.add(GrammarSymbol.epsilon());
            return result;
        }

        boolean allCanBeEpsilon = true;
        for (GrammarSymbol s : sequence) {
            Set<GrammarSymbol> firstS = getFirst(s);
            for (GrammarSymbol sym : firstS) {
                if (!sym.isEpsilon()) {
                    result.add(sym);
                }
            }
            if (!firstS.contains(GrammarSymbol.epsilon())) {
                allCanBeEpsilon = false;
                break;
            }
        }

        if (allCanBeEpsilon) {
            result.add(GrammarSymbol.epsilon());
        }

        return result;
    }

    private void computeFirstSets() {
        // Initialize FIRST sets for terminals and non-terminals
        for (GrammarSymbol t : grammar.getTerminals()) {
            Set<GrammarSymbol> set = new LinkedHashSet<>();
            set.add(t);
            firstSets.put(t, set);
        }
        Set<GrammarSymbol> epsSet = new LinkedHashSet<>();
        epsSet.add(GrammarSymbol.epsilon());
        firstSets.put(GrammarSymbol.epsilon(), epsSet);

        for (GrammarSymbol nt : grammar.getNonTerminals()) {
            firstSets.put(nt, new LinkedHashSet<>());
        }

        // Iterative fixed-point algorithm
        boolean changed = true;
        while (changed) {
            changed = false;
            for (Production p : grammar.getProductions()) {
                GrammarSymbol head = p.getHead();
                Set<GrammarSymbol> headFirst = firstSets.get(head);
                int initialSize = headFirst.size();

                if (p.isEpsilonProduction()) {
                    headFirst.add(GrammarSymbol.epsilon());
                } else {
                    boolean allDeriveEps = true;
                    for (GrammarSymbol s : p.getBody()) {
                        Set<GrammarSymbol> sFirst = firstSets.getOrDefault(s, Collections.emptySet());
                        for (GrammarSymbol sym : sFirst) {
                            if (!sym.isEpsilon()) {
                                headFirst.add(sym);
                            }
                        }
                        if (!sFirst.contains(GrammarSymbol.epsilon())) {
                            allDeriveEps = false;
                            break;
                        }
                    }
                    if (allDeriveEps) {
                        headFirst.add(GrammarSymbol.epsilon());
                    }
                }

                if (headFirst.size() > initialSize) {
                    changed = true;
                }
            }
        }
    }

    private void computeFollowSets() {
        for (GrammarSymbol nt : grammar.getNonTerminals()) {
            followSets.put(nt, new LinkedHashSet<>());
        }

        // Place $ in FOLLOW(StartSymbol)
        GrammarSymbol start = grammar.getStartSymbol();
        followSets.get(start).add(GrammarSymbol.eof());

        // Iterative fixed-point algorithm
        boolean changed = true;
        while (changed) {
            changed = false;
            for (Production p : grammar.getProductions()) {
                GrammarSymbol head = p.getHead();
                List<GrammarSymbol> body = p.getBody();

                for (int i = 0; i < body.size(); i++) {
                    GrammarSymbol B = body.get(i);
                    if (B.isNonTerminal()) {
                        Set<GrammarSymbol> bFollow = followSets.get(B);
                        int initialSize = bFollow.size();

                        List<GrammarSymbol> beta = body.subList(i + 1, body.size());
                        Set<GrammarSymbol> firstBeta = getFirstSequence(beta);

                        for (GrammarSymbol sym : firstBeta) {
                            if (!sym.isEpsilon()) {
                                bFollow.add(sym);
                            }
                        }

                        if (firstBeta.contains(GrammarSymbol.epsilon())) {
                            bFollow.addAll(followSets.get(head));
                        }

                        if (bFollow.size() > initialSize) {
                            changed = true;
                        }
                    }
                }
            }
        }
    }
}
