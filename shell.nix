{ pkgs ? import <nixpkgs> {
    # Этой строкой мы разрешаем использование любых несвободных пакетов
    config.allowUnfree = true;
  }
}:

pkgs.mkShell {
  buildInputs = with pkgs; [
    chromedriver
    google-chrome   # Google Chrome теперь будет разрешён
    jdk17
    maven
  ];

  shellHook = ''
    echo "Окружение готово. Google Chrome разрешён."
    echo "  chromedriver --version"
    echo "  google-chrome-stable --version"
  '';
}
