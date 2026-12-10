tarea = ""
tareas = {}
tareas_criticas = 0

while (tarea != "salir"):
    tarea = input("Introduzca la tarea: ")
    nivel_urgencia = input("Introduzca el nivel de urgencia: \n 1: Alta \n 2: Media \n 3: Baja")
    
    if (nivel_urgencia != 1 and nivel_urgencia != 2 and nivel_urgencia != 3): # Nivel de urgencia me dijiste en clase que te lo comentara para que te acordaras de que no funcionaba por la cara
        print("El nivel de urgencia no es valido.")
    else:
        if nivel_urgencia == 1:
            tareas.insert(0, tarea)
            tareas_criticas + 1
        elif nivel_urgencia == 2 or nivel_urgencia == 3:
            tareas.append(tarea)

# Mostrar tareas.
for tarea in tareas:
    print(tarea)

# Eliminar
tarea_objetivo = input("Introduzca la tarea a eliminar")
tareas.remove(tarea_objetivo)

# Mostrar ultimo y eliminarlo
ultima_tarea = tarea.pop()
print(f"Ultima tarea: {ultima_tarea}")
tareas.remove(ultima_tarea)

# Copiar
copia_tareas = tareas.copy()

# Ordenar tareas
tareas_ordenadas = sorted(tareas, key=len)

# 