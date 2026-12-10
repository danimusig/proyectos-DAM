cant_numeros = int(input("Introduzca la cantidad de numeros que quiera calcular: "))
acumulador = 0
if (cant_numeros < 0):
    print("No puede ser menor a 0")
elif (not isinstance(cant_numeros, int)):
    print(f"Se ha introducido un valor de tipo no valido: {type(cant_numeros)}")
else:
    
    for i in range(cant_numeros):
        num_usuario = int(input("Introduzca uno a uno los numeros: "))
        
        if (not isinstance(cant_numeros, int)):
            print(f"Se ha introducido un valor de tipo no valido: {type(num_usuario)}")
        else:
            acumulador += num_usuario
            print(f"Num en binario: {bin(num_usuario)}")

            if (num_usuario < 0):
                print("El numero es negativo.")
                print(f"Valor absoluto: {abs(num_usuario)}")
            elif (num_usuario == 0):
                print("El numero es 0.")
            if (num_usuario % 2 == 0 and num_usuario > 0):
                print(f"El numero {num_usuario} es par y positivo.")
            elif(num_usuario % 2 != 0 and num_usuario > 0):
                print(f"El numero {num_usuario} es impar y positivo.")
            
print(f"La media aritmética es : {acumulador / cant_numeros}")


