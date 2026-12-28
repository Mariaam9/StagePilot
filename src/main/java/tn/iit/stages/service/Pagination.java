package tn.iit.stages.service;

import java.util.function.Function;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class Pagination {
    public static final int TAILLE_PAGE = 6;

    private Pagination() {}

    public static <T> Page<T> charger(int page, Sort tri, Function<Pageable, Page<T>> recherche) {
        int numero = Math.max(0, Math.min(page, Integer.MAX_VALUE / TAILLE_PAGE));
        Page<T> resultat = recherche.apply(PageRequest.of(numero, TAILLE_PAGE, tri));
        int derniere = Math.max(0, resultat.getTotalPages() - 1);
        return numero > derniere
                ? recherche.apply(PageRequest.of(derniere, TAILLE_PAGE, tri))
                : resultat;
    }
}
