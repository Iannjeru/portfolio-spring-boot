package com.ian.portfolio;

import jakarta.persistence.GenerationType;

public @interface GenaratedValue {

    GenerationType strategy();

}
