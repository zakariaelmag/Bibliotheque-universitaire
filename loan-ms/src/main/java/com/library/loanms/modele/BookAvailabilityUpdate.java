package com.library.loanms.modele;

// book-ms ignore les champs absents : on n'envoie que "available".
public record BookAvailabilityUpdate(Boolean available) {
}
