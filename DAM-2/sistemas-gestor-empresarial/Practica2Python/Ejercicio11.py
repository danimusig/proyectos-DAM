print("CALCULADORA DE POTENCIAS")

base = float(input("Introduzca un  numero real: "))
exponente = int(input("Introduzca un entero positivo: "))
resultado = 1.0

for x in range(exponente):
    resultado*=base

print(f"El resultado de la pontencia es {resultado}")