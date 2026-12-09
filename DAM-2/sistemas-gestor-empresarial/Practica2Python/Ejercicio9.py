num_filas = int(input("Ingrese el numero de filas: "))

for x in range(num_filas):
    for i in range(x):
        print(i+1, end='')
    print()
