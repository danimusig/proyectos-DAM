print("SUMA DE NÚMEROS INTRODUCIDOS POR TECLADO")

num = 0.0
resultado = 0.0
señal_salida = False

while señal_salida != True:
    num = float(input("Introduzca un numero decimal para sumarlo: "))
    if (num < 4):
        señal_salida = True
    else: 
        resultado += num

print(f"El resultado es: {resultado}")