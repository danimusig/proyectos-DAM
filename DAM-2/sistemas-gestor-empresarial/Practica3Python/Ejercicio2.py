lista_caracteres = [0] * 10
caracter = ''

for x in range(len(lista_caracteres)):
    caracter = input(f'Introduzca caracteres de uno en uno: ')
    lista_caracteres.append(caracter)

print(lista_caracteres)

lista_caracteres[0], lista_caracteres[-1] = lista_caracteres[-1], lista_caracteres[0]

print(lista_caracteres)