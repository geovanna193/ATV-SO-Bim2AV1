(def codigo-re-verbose
  #"(?x)
    (?<! [\p{L}\p{N}] )   # nada de letra/número imediatamente antes
    CH-                   # prefixo literal, maiúsculo
    [0-9]{4}              # exatamente 4 algarismos ASCII
    (?! [\p{L}\p{N}] )    # nada de letra/número imediatamente depois
  ")