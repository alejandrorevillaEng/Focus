package com.ucam.focus

import com.ucam.focus.domain.reglas.ReglasSensor
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReglasSensorTest {

    @Test
    fun `boca arriba no cuenta y boca abajo si`() {
        assertFalse(ReglasSensor.bocaAbajo(z = 9.8f, cerca = null, estabaBocaAbajo = false))
        assertTrue(ReglasSensor.bocaAbajo(z = -9.8f, cerca = null, estabaBocaAbajo = false))
    }

    @Test
    fun `entre los dos umbrales mantiene lo que habia`() {
        // −7: no basta para ponerlo boca abajo, pero tampoco para darlo por levantado
        assertFalse(ReglasSensor.bocaAbajo(z = -7f, cerca = null, estabaBocaAbajo = false))
        assertTrue(ReglasSensor.bocaAbajo(z = -7f, cerca = null, estabaBocaAbajo = true))
        assertFalse(ReglasSensor.bocaAbajo(z = -5f, cerca = null, estabaBocaAbajo = true))
    }

    @Test
    fun `si hay sensor de proximidad tiene que estar tapado`() {
        assertFalse(ReglasSensor.bocaAbajo(z = -9.8f, cerca = false, estabaBocaAbajo = false))
        assertTrue(ReglasSensor.bocaAbajo(z = -9.8f, cerca = true, estabaBocaAbajo = false))
    }
}
