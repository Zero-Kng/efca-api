package com.efca.api;

import com.efca.api.model.Domain;
import com.efca.api.model.Question;
import com.efca.api.service.QuestionBank;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuestionBankTest {

    private final QuestionBank bank = new QuestionBank();

    @Test
    void hasSixteenQuestionsWithUniqueIds() {
        assertEquals(16, bank.size());
        assertEquals(16, new HashSet<>(bank.all().stream().map(Question::id).toList()).size());
    }

    @Test
    void onlyQuestionNineIsReverseScored() {
        List<String> reverse = bank.all().stream().filter(Question::reverseScored).map(Question::id).toList();

        assertEquals(List.of("q9"), reverse);
    }

    @ParameterizedTest
    @CsvSource({
        "HEDONICO, 4",
        "HIPERFAGICO, 3",
        "EMOCIONAL, 4",
        "COMPULSIVO, 2",
        "DESORGANIZADO, 3"
    })
    void itemsPerDomainMatchTheInstrument(Domain domain, long expected) {
        assertEquals(expected, bank.all().stream().filter(q -> q.domain() == domain).count());
    }

    /** Divisão publicada: Anger et al. 2022 (Figura 1) e validação brasileira de 2025 (Tabela 3). */
    @ParameterizedTest
    @CsvSource({
        "DESORGANIZADO, q9 q11 q16",
        "HEDONICO, q5 q8 q12 q14",
        "COMPULSIVO, q13 q15",
        "EMOCIONAL, q2 q4 q7 q10",
        "HIPERFAGICO, q1 q3 q6"
    })
    void eachDomainHasThePublishedItems(Domain domain, String ids) {
        List<String> actual = bank.all().stream().filter(q -> q.domain() == domain).map(Question::id).toList();

        assertEquals(List.of(ids.split(" ")), actual);
    }

    @Test
    void lookupIsExactAndCaseSensitive() {
        assertTrue(bank.exists("q1"));
        assertFalse(bank.exists("Q1"));
        assertFalse(bank.exists("q17"));
    }

    @Test
    void questionListCannotBeModified() {
        assertThrows(UnsupportedOperationException.class, () -> bank.all().clear());
    }
}
